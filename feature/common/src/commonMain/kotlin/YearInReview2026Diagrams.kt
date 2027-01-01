import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val yearReviewAiBlue = Color(0xFF4DADF7)
private val yearReviewMutedBar = Color(0xFF5A5A64)
private val yearReviewGreen = Color(0xFF81C784)

private enum class YearReviewStatsTab(val label: String) {
    YOY("2025 vs 2026"),
    MONTHLY("月別コミット"),
    BREAKDOWN("曜日・内訳"),
}

@Composable
fun YearInReview2026StatsDemo() {
    var selectedTab by remember { mutableStateOf(YearReviewStatsTab.YOY) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(surfaceColor())
            .border(1.dp, cardBorderColor(), RoundedCornerShape(12.dp))
            .padding(20.dp)
    ) {
        Text(
            text = "2026年の個人 GitHub 活動データ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = accentTextColor()
        )
        Text(
            text = "rwadada の個人リポジトリ集計（エージェント・ボット作成分を含む）",
            fontSize = 12.sp,
            color = secondaryTextColor(),
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YearReviewStatsTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) selectedTextColor().copy(alpha = 0.18f)
                            else backgroundColor()
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) selectedTextColor() else cardBorderColor(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) selectedTextColor() else secondaryTextColor()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            YearReviewStatsTab.YOY -> YearOverYearTab()
            YearReviewStatsTab.MONTHLY -> MonthlyCommitsTab()
            YearReviewStatsTab.BREAKDOWN -> WeekdayAndRepoBreakdownTab()
        }
    }
}

private data class YoyMetric(
    val label: String,
    val v2025: String,
    val v2026: String,
    val badge: String,
    val ratio2025: Float,
)

@Composable
private fun YearOverYearTab() {
    val metrics = listOf(
        YoyMetric("マージされた PR", "10", "1,072", "約107倍", 0.02f),
        YoyMetric("作られた Issue", "16", "809", "約51倍", 0.03f),
        YoyMetric("既定ブランチへのコミット", "97", "3,797", "約39倍", 0.04f),
        YoyMetric("リリース（タグ）", "6", "53", "約9倍", 0.11f),
        YoyMetric("動きのあったリポジトリ", "7", "16", "2.3倍", 0.44f),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YearReviewLegend(color = yearReviewMutedBar, label = "2025年")
            YearReviewLegend(color = selectedTextColor(), label = "2026年")
        }

        metrics.forEach { metric ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(backgroundColor())
                    .border(1.dp, cardBorderColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = metric.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentTextColor()
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(selectedTextColor().copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = metric.badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = selectedTextColor()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalMetricBar(
                    yearLabel = "2025",
                    valueLabel = metric.v2025,
                    fraction = metric.ratio2025,
                    barColor = yearReviewMutedBar
                )
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalMetricBar(
                    yearLabel = "2026",
                    valueLabel = metric.v2026,
                    fraction = 1.0f,
                    barColor = selectedTextColor()
                )
            }
        }
    }
}

@Composable
private fun HorizontalMetricBar(
    yearLabel: String,
    valueLabel: String,
    fraction: Float,
    barColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = yearLabel,
            fontSize = 11.sp,
            color = secondaryTextColor(),
            modifier = Modifier.width(36.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(codeBlockBackgroundColor())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(barColor)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = valueLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accentTextColor(),
            textAlign = TextAlign.End,
            modifier = Modifier.width(46.dp)
        )
    }
}

private data class MonthlyCommitPoint(
    val month: String,
    val count: Int,
    val phase: Int, // 0: 上半期(flow), 1: 9月(Detour), 2: 10-12月(Tripolio中心)
)

@Composable
private fun MonthlyCommitsTab() {
    val months = listOf(
        MonthlyCommitPoint("1月", 73, 0),
        MonthlyCommitPoint("2月", 23, 0),
        MonthlyCommitPoint("3月", 0, 0),
        MonthlyCommitPoint("4月", 78, 0),
        MonthlyCommitPoint("5月", 103, 0),
        MonthlyCommitPoint("6月", 141, 0),
        MonthlyCommitPoint("7月", 308, 0),
        MonthlyCommitPoint("8月", 2, 0),
        MonthlyCommitPoint("9月", 580, 1),
        MonthlyCommitPoint("10月", 847, 2),
        MonthlyCommitPoint("11月", 840, 2),
        MonthlyCommitPoint("12月", 802, 2),
    )
    val maxCount = 847f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YearReviewLegend(color = yearReviewMutedBar, label = "1〜8月（flow中心）")
            YearReviewLegend(color = yearReviewAiBlue, label = "9月（Detour立ち上げ）")
            YearReviewLegend(color = selectedTextColor(), label = "10〜12月（Tripolio・ファクトリー）")
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor())
                .border(1.dp, cardBorderColor(), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                months.forEach { item ->
                    val barColor = when (item.phase) {
                        1 -> yearReviewAiBlue
                        2 -> selectedTextColor()
                        else -> yearReviewMutedBar
                    }
                    val barHeight = if (item.count == 0) 2.dp
                    else ((item.count / maxCount) * 130f).coerceAtLeast(4f).dp

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = item.count.toString(),
                            fontSize = 9.sp,
                            color = if (item.phase == 2) selectedTextColor() else secondaryTextColor(),
                            fontWeight = if (item.phase >= 1) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(barHeight)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.month,
                            fontSize = 10.sp,
                            color = secondaryTextColor(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Text(
            text = "10〜12月のコミット 2,489件のうち 84% が Tripolio。8月の一息を挟んで、秋以降に開発のペースが一気に切り替わりました。",
            fontSize = 12.sp,
            color = secondaryTextColor(),
            lineHeight = 18.sp
        )
    }
}

private data class WeekdayMergePoint(
    val day: String,
    val count: Int,
    val isWeekend: Boolean,
)

private data class RepoSharePoint(
    val name: String,
    val count: Int,
    val percent: Int,
    val color: Color,
)

@Composable
private fun WeekdayAndRepoBreakdownTab() {
    val weekdays = listOf(
        WeekdayMergePoint("月", 125, false),
        WeekdayMergePoint("火", 110, false),
        WeekdayMergePoint("水", 84, false),
        WeekdayMergePoint("木", 66, false),
        WeekdayMergePoint("金", 47, false),
        WeekdayMergePoint("土", 252, true),
        WeekdayMergePoint("日", 388, true),
    )
    val maxDay = 388f

    val repoShares = listOf(
        RepoSharePoint("Tripolio", 732, 68, selectedTextColor()),
        RepoSharePoint("Detour", 250, 23, yearReviewAiBlue),
        RepoSharePoint("flow", 65, 6, yearReviewGreen),
        RepoSharePoint("その他", 25, 3, yearReviewMutedBar),
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor())
                .border(1.dp, cardBorderColor(), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "曜日別マージ PR（日本時間）",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentTextColor()
                )
                Text(
                    text = "土日 640件（60%）",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = selectedTextColor()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                weekdays.forEach { day ->
                    val barHeight = ((day.count / maxDay) * 86f).coerceAtLeast(6f).dp
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = day.count.toString(),
                            fontSize = 10.sp,
                            fontWeight = if (day.isWeekend) FontWeight.Bold else FontWeight.Normal,
                            color = if (day.isWeekend) selectedTextColor() else secondaryTextColor()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .height(barHeight)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (day.isWeekend) selectedTextColor() else yearReviewMutedBar)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = day.day,
                            fontSize = 11.sp,
                            fontWeight = if (day.isWeekend) FontWeight.Bold else FontWeight.Normal,
                            color = if (day.isWeekend) accentTextColor() else secondaryTextColor()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "平日は金曜に向かって減少し、土日に一気に進むリズム。最多マージ日は 12/26（土）の 46件でした。",
                fontSize = 11.sp,
                color = secondaryTextColor(),
                lineHeight = 16.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor())
                .border(1.dp, cardBorderColor(), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "マージ PR の内訳（計 1,072件）",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = accentTextColor()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repoShares.forEach { repo ->
                    Box(
                        modifier = Modifier
                            .weight(repo.percent.toFloat())
                            .fillMaxHeight()
                            .background(repo.color)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repoShares.forEach { repo ->
                    YearReviewLegend(
                        color = repo.color,
                        label = "${repo.name} ${repo.percent}% (${repo.count})"
                    )
                }
            }
        }
    }
}

@Composable
private fun YearReviewLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = secondaryTextColor()
        )
    }
}

@Composable
fun HumanAiBoundary2026Diagram() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(surfaceColor())
            .border(1.dp, cardBorderColor(), RoundedCornerShape(12.dp))
            .padding(20.dp)
    ) {
        Text(
            text = "2026年末の現在地：AI に任せられる領域と、人間が残る領域",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = accentTextColor()
        )
        Text(
            text = "ソフトウェアファクトリーを回してみて見えてきた、計算機と人間の境界線",
            fontSize = 12.sp,
            color = secondaryTextColor(),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BoundaryColumnCard(
                        modifier = Modifier.weight(1f),
                        badge = "AI / FACTORY",
                        title = "計算・合理・並列実行の領域",
                        accent = yearReviewAiBlue,
                        items = listOf(
                            "実装の量産と並列実行" to "1 PR = 1 Issue の開発ループで、明確なタスクを圧倒的な速度で回す。",
                            "機械的な検証とガードレール" to "テスト・E2E・画面差分・Lint で壊れた箇所を自動で検知する。",
                            "条件内での最適解探索" to "ゴールと制約が決まっている範囲での試行錯誤やリファクタリング。"
                        )
                    )
                    BoundaryColumnCard(
                        modifier = Modifier.weight(1f),
                        badge = "HUMAN / ENGINEER",
                        title = "嗅覚・意思決定・情緒の領域",
                        accent = selectedTextColor(),
                        items = listOf(
                            "シニアの嗅覚（「なんか怪しい」）" to "AI でも後から検知できるが、パッと見た瞬間に違和感へ気づくリードタイムの差。",
                            "やる／やらないの意思決定" to "「合理的かもしれないが、正しくない」提案をコアバリューから見抜く。",
                            "情緒的価値の設計" to "計算機で最適化しただけでは生み出せない体験・手触り・納得感。"
                        )
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BoundaryColumnCard(
                        modifier = Modifier.fillMaxWidth(),
                        badge = "AI / FACTORY",
                        title = "計算・合理・並列実行の領域",
                        accent = yearReviewAiBlue,
                        items = listOf(
                            "実装の量産と並列実行" to "1 PR = 1 Issue の開発ループで、明確なタスクを圧倒的な速度で回す。",
                            "機械的な検証とガードレール" to "テスト・E2E・画面差分・Lint で壊れた箇所を自動で検知する。",
                            "条件内での最適解探索" to "ゴールと制約が決まっている範囲での試行錯誤やリファクタリング。"
                        )
                    )
                    BoundaryColumnCard(
                        modifier = Modifier.fillMaxWidth(),
                        badge = "HUMAN / ENGINEER",
                        title = "嗅覚・意思決定・情緒の領域",
                        accent = selectedTextColor(),
                        items = listOf(
                            "シニアの嗅覚（「なんか怪しい」）" to "AI でも後から検知できるが、パッと見た瞬間に違和感へ気づくリードタイムの差。",
                            "やる／やらないの意思決定" to "「合理的かもしれないが、正しくない」提案をコアバリューから見抜く。",
                            "情緒的価値の設計" to "計算機で最適化しただけでは生み出せない体験・手触り・納得感。"
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BoundaryColumnCard(
    modifier: Modifier,
    badge: String,
    title: String,
    accent: Color,
    items: List<Pair<String, String>>,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor())
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(accent.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badge,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = accentTextColor()
        )
        items.forEach { (itemTitle, itemDesc) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(surfaceColor())
                    .border(1.dp, cardBorderColor(), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = itemTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = itemDesc,
                    fontSize = 11.sp,
                    color = secondaryTextColor(),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

private data class ShiftRowData(
    val axis: String,
    val from2026: String,
    val to2027: String,
)

@Composable
fun ShiftTo2027Diagram() {
    val shifts = listOf(
        ShiftRowData(
            axis = "本業",
            from2026 = "遊撃・各案件サポート / リーダー初動と物量対応",
            to2027 = "「指揮する」プロジェクトマネジメント + ファクトリー横展開でリードタイム削減"
        ),
        ShiftRowData(
            axis = "個人開発",
            from2026 = "0->1 で作り切る（Detour / Tripolio / 開発ファクトリー）",
            to2027 = "1->10 フェーズへ / toC に加えて団体・企業への営業活動"
        ),
        ShiftRowData(
            axis = "技術との距離感",
            from2026 = "技術屋として手を動かして突破する中心軸",
            to2027 = "越境して事業・組織を見る（Android / Kotlin は好きで追い続ける）"
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(surfaceColor())
            .border(1.dp, cardBorderColor(), RoundedCornerShape(12.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "2026年から2027年への立ち位置シフト",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = accentTextColor()
            )
            Text(
                text = "好きな技術を手元に置きつつ、「技術屋」からもう一段外へ越境する",
                fontSize = 12.sp,
                color = secondaryTextColor(),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        shifts.forEach { row ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(backgroundColor())
                    .border(1.dp, cardBorderColor(), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = row.axis,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentTextColor()
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 500.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ShiftBadgeBox(
                                modifier = Modifier.weight(1f),
                                year = "2026",
                                text = row.from2026,
                                highlighted = false
                            )
                            ShiftArrow(horizontal = true)
                            ShiftBadgeBox(
                                modifier = Modifier.weight(1f),
                                year = "2027",
                                text = row.to2027,
                                highlighted = true
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShiftBadgeBox(
                                modifier = Modifier.fillMaxWidth(),
                                year = "2026",
                                text = row.from2026,
                                highlighted = false
                            )
                            ShiftArrow(horizontal = false)
                            ShiftBadgeBox(
                                modifier = Modifier.fillMaxWidth(),
                                year = "2027",
                                text = row.to2027,
                                highlighted = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftBadgeBox(
    modifier: Modifier,
    year: String,
    text: String,
    highlighted: Boolean,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (highlighted) selectedTextColor().copy(alpha = 0.12f)
                else surfaceColor()
            )
            .border(
                width = 1.dp,
                color = if (highlighted) selectedTextColor().copy(alpha = 0.5f) else cardBorderColor(),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(10.dp)
    ) {
        Text(
            text = year,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) selectedTextColor() else secondaryTextColor()
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal,
            color = if (highlighted) accentTextColor() else secondaryTextColor(),
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun ShiftArrow(horizontal: Boolean) {
    val arrowColor = selectedTextColor()
    Canvas(
        modifier = if (horizontal) Modifier.size(width = 20.dp, height = 14.dp)
        else Modifier.size(width = 14.dp, height = 18.dp)
    ) {
        val stroke = 2.dp.toPx()
        if (horizontal) {
            val midY = size.height / 2f
            val endX = size.width - 2.dp.toPx()
            val head = 4.5.dp.toPx()
            drawLine(arrowColor, Offset(1.dp.toPx(), midY), Offset(endX, midY), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(arrowColor, Offset(endX - head, midY - head), Offset(endX, midY), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(arrowColor, Offset(endX - head, midY + head), Offset(endX, midY), strokeWidth = stroke, cap = StrokeCap.Round)
        } else {
            val midX = size.width / 2f
            val endY = size.height - 2.dp.toPx()
            val head = 4.5.dp.toPx()
            drawLine(arrowColor, Offset(midX, 1.dp.toPx()), Offset(midX, endY), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(arrowColor, Offset(midX - head, endY - head), Offset(midX, endY), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(arrowColor, Offset(midX + head, endY - head), Offset(midX, endY), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}
