# Graph Report - Honbap  (2026-11-04)

## Corpus Check
- Corpus is ~2,866 words - fits in a single context window. You may not need a graph.

## Summary
- 99 nodes · 128 edges · 11 communities (1 shown, 10 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Onboarding Screens
- Instrumented Test
- MainActivity
- Unit Test

## God Nodes (most connected - your core abstractions)
1. `OnBoarding()` - 7 edges
2. `HonbapLottie()` - 6 edges
3. `HonbapTheme()` - 6 edges
4. `OnboardingPageContent()` - 5 edges
5. `OnBoardingPreview()` - 5 edges
6. `FirstOnboardingPagePreview()` - 5 edges
7. `ExampleInstrumentedTest` - 4 edges
8. `WelcomeScreen()` - 4 edges
9. `GetStarted()` - 4 edges
10. `MainActivity` - 3 edges

## Surprising Connections (you probably didn't know these)
- `OnBoardingPreview()` --calls--> `HonbapTheme()`  [EXTRACTED]
  app/src/main/java/com/example/honbap/MainActivity.kt → app/src/main/java/com/example/honbap/ui/theme/Theme.kt
- `FirstOnboardingPagePreview()` --calls--> `HonbapTheme()`  [EXTRACTED]
  app/src/main/java/com/example/honbap/MainActivity.kt → app/src/main/java/com/example/honbap/ui/theme/Theme.kt

## Import Cycles
- None detected.

## Communities (11 total, 10 thin omitted)

### Community 2 - "Onboarding Screens"
Cohesion: 0.33
Nodes (8): FirstOnboardingPagePreview(), GetStarted(), HonbapLottie(), OnBoarding(), OnboardingPageContent(), OnBoardingPreview(), WelcomeScreen(), HonbapTheme()

## Knowledge Gaps
- **10 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `HonbapTheme()` connect `Onboarding Screens` to `Compose UI Primitives`, `Theme & Color Scheme`, `MainActivity`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `Compose UI Primitives` be split into smaller, more focused modules?**
  _Cohesion score 0.044444444444444446 - nodes in this community are weakly interconnected._
- **Why does `OnBoarding()` connect `Onboarding Screens` to `Compose UI Primitives`, `MainActivity`?**
  _High betweenness centrality (0.005) - this node is a cross-community bridge._
- **Why does `MainActivity` connect `MainActivity` to `Compose UI Primitives`?**
  _High betweenness centrality (0.003) - this node is a cross-community bridge._