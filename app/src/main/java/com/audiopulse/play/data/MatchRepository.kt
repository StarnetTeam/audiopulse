package com.audiopulse.play.data

import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Mirrors AudioPulse's schedule.py fields: teams, score, status, time, broadcaster and crests. */
data class MatchItem(
    val league: String,
    val home: String,
    val away: String,
    val score: String,
    val status: String,
    val time: String,
    val broadcaster: String,
    val channelKey: String?,
    val homeLogo: String?,
    val awayLogo: String?
)

class MatchRepository {
    fun loadToday(): List<MatchItem> {
        val day = SimpleDateFormat("MM/dd/yyyy", Locale.US).format(Calendar.getInstance().time)
        val html = Jsoup.connect("https://www.yallakora.com/match-center?date=$day")
            .userAgent("Mozilla/5.0 (Android TV; AudioPulse Play)")
            .header("Accept-Language", "ar,en;q=0.8")
            .timeout(12_000).get()
        return parse(html)
    }

    fun parse(document: org.jsoup.nodes.Document): List<MatchItem> {
        val out = mutableListOf<MatchItem>()
        for (item in document.select("li.liItem, [livescorematchid], .matchCard, .teamsData")) {
            val homeNode = item.selectFirst(".teamA p, .teamA .teamName, .teamHome p, .teamHome .teamName, .team1 p")
            val awayNode = item.selectFirst(".teamB p, .teamB .teamName, .teamAway p, .teamAway .teamName, .team2 p")
            val home = homeNode?.text()?.trim().orEmpty()
            val away = awayNode?.text()?.trim().orEmpty()
            if (home.isBlank() || away.isBlank()) continue
            val scores = item.select(".MResult .score, .MResult .scoreboard, .scoreBoard .score").map { it.text().trim() }.filter { it.matches(Regex("\\d+")) }
            val score = if (scores.size >= 2) "${scores[0]} - ${scores[1]}" else ""
            val channel = item.selectFirst(".channel")?.text()?.trim().orEmpty()
            out += MatchItem(
                league = item.parents().firstOrNull { it.hasClass("matchCard") }?.selectFirst(".tourTitle h2")?.text()?.trim().orEmpty(),
                home = home,
                away = away,
                score = score,
                status = item.selectFirst(".matchStatus, .status, .result")?.text()?.trim().orEmpty(),
                time = item.selectFirst(".time, .date, .matchTime")?.text()?.trim()?.let { Regex("\\d{1,2}:\\d{2}").find(it)?.value }.orEmpty(),
                broadcaster = channel,
                channelKey = channelKey(channel),
                homeLogo = item.selectFirst(".teamA img, .teamHome img, .team1 img")?.let { it.absUrl("src").ifBlank { it.absUrl("data-src") } },
                awayLogo = item.selectFirst(".teamB img, .teamAway img, .team2 img")?.let { it.absUrl("src").ifBlank { it.absUrl("data-src") } }
            )
        }
        return out
    }

    fun render(items: List<MatchItem>): String = if (items.isEmpty()) {
        "لا توجد مباريات مرتبطة بقنوات ناقلة اليوم"
    } else items.joinToString("\n\n") { m ->
        val channel = m.broadcaster.ifBlank { "القناة الناقلة غير محددة" }
        val logos = listOfNotNull(m.homeLogo?.takeIf { it.isNotBlank() }, m.awayLogo?.takeIf { it.isNotBlank() }).joinToString(" | ")
        "${m.league.ifBlank { "مباراة اليوم" }}\n${m.home}  ${m.score.ifBlank { "-" }}  ${m.away}\n${m.time.ifBlank { m.status.ifBlank { "لم يبدأ" } }}  •  $channel" + if (logos.isBlank()) "" else "\nشعارات: $logos"
    }

    private fun channelKey(raw: String): String? {
        val t = raw.lowercase(Locale.US).replace(Regex("\\s+"), " ")
        val brand = when {
            Regex("be ?in|بى? ?ان|بين سبورت").containsMatchIn(t) -> "bein"
            Regex("ssc|اس اس سي").containsMatchIn(t) -> "ssc"
            Regex("abu dhabi|ابوظبي|أبو ظبي|ad sport").containsMatchIn(t) -> "ad"
            Regex("alkass|الكاس|الكأس").containsMatchIn(t) -> "alkass"
            Regex("shahid|شاهد").containsMatchIn(t) -> "shahid"
            Regex("thmanyah|ثمانية").containsMatchIn(t) -> "thmanyah"
            Regex("starz").containsMatchIn(t) -> "starz"
            else -> return null
        }
        val extra = if (t.contains("extra") || t.contains("xtra") || t.contains("إكسترا")) "x" else if (t.contains("max")) "m" else ""
        val number = Regex("\\d{1,2}").findAll(t).lastOrNull()?.value ?: ""
        return "$brand:$extra$number"
    }
}
