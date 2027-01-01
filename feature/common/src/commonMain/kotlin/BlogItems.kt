import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

data class BlogItem(
    val path: String,
    val title: String,
    val date: String,
    val type: Type,
    val summary: String = "",
    val composableItems: List<@Composable () -> Unit> = emptyList()
) {
    enum class Type {
        TECH,
        TRAVEL,
        BOOKS,
    }
}

val blogItems = listOf(
    BlogItem(
        path = "article/tech/AboutKotlinWasm.md",
        title = "About Kotlin Wasm",
        date = "2024-02-19",
        type = BlogItem.Type.TECH,
        summary = "Kotlin/Wasm, a new alternative to Kotlin/JS, shows promising performance for web applications using Kotlin Multiplatform. With its integration in Compose for Web, developers can build web UIs similarly to Android UIs using SKIA for rendering. Despite being in alpha, it offers easy setup for Kotlin-based web projects, though some features, like screen navigation, require workarounds.",
        composableItems = listOf {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                LoadingDots()
            }
        }
    ),
    BlogItem(
        path = "article/tech/QualityInSoftwareDevelopment-MyValuesAndApproach.md",
        title = "Quality in Software Development: My Values and Approach",
        date = "2024-06-02",
        type = BlogItem.Type.TECH,
        summary = "Software quality involves both external factors like reliability and usability, and internal factors such as code readability and reduced complexity. Improving quality through refactoring and adopting new technologies is effective, but it's essential to define clear goals and ensure team cohesion."
    ),
    BlogItem(
        path = "article/tech/BlogUpdate2026.md",
        title = "ブログの構成をアップデートしました 2026",
        date = "2026-02-22",
        type = BlogItem.Type.TECH,
        summary = "ブログ構成のアップデート内容をまとめました。Kotlin 2.1とCompose 1.7への刷新、自作Markdownパーサーからの卒業、AST解析による本格的なIDE風シンタックスハイライト、そしてWasmにおける日本語フォントの「豆腐」問題の解決策について解説します。"
    ),
    BlogItem(
        path = "article/tech/ComposeArchitecture202602.md",
        title = "個人的に思うJetpack Composeにおける画面構成のパターンについて",
        date = "2026-02-24",
        type = BlogItem.Type.TECH,
        summary = "Jetpack Composeにおけるモダンな画面レイアウトアーキテクチャについて考察します。ViewModelの存在意義から、UiStateの切り分け、Route/Screen/Contentでの役割分割、さらにはActionsパターンとUseCaseの活用まで、実践的なベストプラクティスを紹介します。",
        composableItems = listOf(
            { PackageStructureDemo() },
            { ArchitectureDemo() }
        )
    ),
    BlogItem(
        path = "article/tech/AndroidAuto202602.md",
        title = "Androidエンジニアが愛車と通信したくてAndroid Autoで遊んでみた話",
        date = "2026-02-26",
        type = BlogItem.Type.TECH,
        summary = "Androidエンジニアが愛車（メルセデス・ベンツ）のデータを取得して車載ディスプレイに表示しようと奮闘した記録。AAOSとAndroid Autoの違いから、Car App Library (CarHardwareManager) を用いた車速データの取得・表示まで、実装例を交えて解説します。",
        composableItems = listOf(
            { AndroidAutoComparisonTable() },
            { AndroidAutoArchitectureComparison() },
            { AndroidAutoHardwareDataTable() },
            { AndroidAutoVideoPlayer("images/android_auto_second.mp4") },
            { AndroidAutoVideoPlayer("images/android_auto_third.mp4") },
            { AndroidAutoVideoPlayer("images/android_auto_fourth.mp4") },
            { AndroidAutoVideoPlaceholder() }
        )
    ),
    BlogItem(
        path = "article/tech/AiCodingBottleneck2026.md",
        title = "AIコーディングツールとの付き合い方、現時点での個人的な所感",
        date = "2026-08-16",
        type = BlogItem.Type.TECH,
        summary = "AIコーディングツールの進化に伴う「丸投げ」の代償、人間が方針を指示するサポーター利用のコスパ、順調に実装が走るなかで新たに浮かび上がった「ボトルネックの移動」という本質的な課題について考察します。",
        composableItems = listOf(
            { RoleDivisionDiagram() }
        )
    ),
    BlogItem(
        path = "article/tech/DetourNetworkDebugTool202609.md",
        title = "ネットワークデバッグツール作った話",
        date = "2026-09-13",
        type = BlogItem.Type.TECH,
        summary = "既存のHTTPデバッグプロキシに感じていた不満から、ターミナルファースト＋リアルタイムWebダッシュボードのDetourを個人開発した経緯を紹介します。Rule EngineによるMock/Route/Rewrite/Breakpoint、Rule Profiles、LAN公開、ダッシュボードでのgRPCデコードなど主要機能の解説、v1.0到達までの経緯、Claude Codeを使ったAIコーディング実践の記録も交えています。",
        composableItems = listOf(
            { RuleEngineDemo() }
        )
    ),
    BlogItem(
        path = "article/tech/YearInReview2026To2027.md",
        title = "2026年の振り返りと、2027年に向けて — 「技術屋」から少し越境した1年",
        date = "2027-01-01",
        type = BlogItem.Type.TECH,
        summary = "AI活用の本格化とリーダーとしての葛藤を経験した本業、PR数が前年比約107倍へ跳ね上がった下期の個人開発（Detour・Tripolio・ソフトウェアファクトリー構築）を振り返ります。やり切って見えたAIの限界と「情緒的価値」、0→1の壁、そして2027年に向けて「指揮」と「1→10・営業」へ越境していく現在地をまとめました。",
        composableItems = listOf(
            { YearInReview2026StatsDemo() },
            { HumanAiBoundary2026Diagram() },
            { ShiftTo2027Diagram() }
        )
    ),
)

val BlogItem.slug: String
    get() = path.substringAfterLast('/').removeSuffix(".md")

val BlogItem.route: Route
    get() = when (type) {
        BlogItem.Type.TECH -> Route.TechArticle(slug)
        BlogItem.Type.TRAVEL -> Route.Travel
        BlogItem.Type.BOOKS -> Route.Books
    }
