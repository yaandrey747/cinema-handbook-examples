# CinemaHandbook — selected Kotlin Multiplatform examples

This portfolio repository is a selected commercial-project case, not a complete application or an independently runnable Compose app. Selected excerpts are published with the portfolio owner’s confirmation; no general open-source license is asserted. No chat implementation, server, secrets, customer data, original Git history or production configuration is included. The original checkout is unchanged.

## Code map

- `source-excerpts/feature/home`: home screen and ViewModel, separate feed/tab state and paginated lists, event routing, UI components, repository/use case contracts. Two chat-routing calls were replaced with comments; no chat feature is presented.
- `source-excerpts/feature/ads/presentation`: listing creation state/events, ViewModel and Compose UI. Includes bottom sheets for profession, experience, employment, cities, payment period, moderation confirmation, draft confirmation, rules, date picker and images flow.
- `source-excerpts/feature/ads/api`: use case contracts; no remote transport.
- `source-excerpts/feature/base`: selectors, reusable cards, image UI.
- `source-excerpts/core/compose`: reusable theme (color, typography, shapes), platform appearance and shared dialogs.

Most files in source-excerpts are direct source copies, preserving Gradle module and package paths; the home routing redaction and extracted draft bottom sheet are explicitly noted. They depend on the original project graph, Compose resources, and unrelated classes not included. They are for code reading, not compilation. No original UI or production integration has been run from this bundle.

## Runnable validation example

`validation-demo` is a JVM-only smoke-test harness for the exact `AdFormValues.kt` copied from the original project. It uses minimal fake domain models to avoid generated Compose resources and dependencies, and synthetic inputs. It demonstrates required-field/range/date validation and photo readiness/order without network or database. It is not representative of the whole Android/iOS build or UI behavior.

Run from validation-demo: `./gradlew run` with JDK/Gradle and the specified Kotlin plugin available. Gradle may need to download plugin dependencies on a fresh machine.

### Verification on the original Mac (2026-12-23)

- Gradle wrapper offline attempt failed at its file-lock service with a sandbox socket permission error.
- Independently compiled the harness using the already installed Kotlin 2.3.20 JVM compiler and executed the entry point; all 15 assertions passed.
- Compose screen build and Android/iOS device rendering were not verified; excerpts are not a complete dependency graph.
- Heuristic credential scan found no matches in the staged source, and no Git metadata, local configuration or server/chat directories were included. This is not a comprehensive IP or security clearance.
