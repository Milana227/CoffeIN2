# Feature Migration Plan

This plan finishes migration of legacy fragments that still call `SupabaseClient` directly.

## Done (already migrated)
- `AuthorizationFragment` -> `AuthorizationViewModel` + Hilt
- `mainFragment` -> `MainViewModel` + Hilt
- `AuthRepository`, `MainRepository`, and `CredentialsStore` wired through Hilt `AppModule`

## Wave 1: Catalog
Goal: remove direct data access from catalog screens.

Targets:
- `fragments/menuFragment.kt`
- `fragments/CategoryMenuFragment.kt`
- `fragments/FavoriteFragment.kt`

Changes:
1. Introduce `domain/menu/MenuRepository` and `data/menu/SupabaseMenuRepository`.
2. Add `MenuViewModel` with `UiState`/`UiEffect`.
3. Move all Supabase calls from these fragments into repository/use-case level.

Done criteria:
- No `SupabaseClient` usage in migrated fragments.
- Screen behavior unchanged.
- Unit tests for `MenuViewModel` success/error states.

## Wave 2: Basket
Goal: isolate basket and checkout operations.

Targets:
- `fragments/CarfFragment.kt`
- related adapters in `adapters/CartItemAdapter.kt`, `adapters/CheckItemAdapter.kt`

Changes:
1. Add `domain/basket/BasketRepository`.
2. Add `BasketViewModel` with loading and action effects.
3. Keep adapters as UI-only, route mutations through ViewModel.

Done criteria:
- Basket screen reads state from ViewModel.
- No direct coroutine business logic in Fragment.

## Wave 3: Profile and Registration
Goal: unify user/profile operations through repositories.

Targets:
- `fragments/personFragment.kt`
- `fragments/RegistrationFragment.kt`

Changes:
1. Add `domain/profile/ProfileRepository` and `domain/auth/RegistrationRepository`.
2. Add `ProfileViewModel` and `RegistrationViewModel`.
3. Reuse shared error mapping from `core/presentation/ErrorMessageMapper`.

Done criteria:
- No direct `SupabaseClient` calls in both fragments.
- Existing navigation and toasts preserved.

## Quality Gate for each wave
Before merge, run:

```powershell
.\gradlew.bat :app:ktlintCheck --console=plain
.\gradlew.bat :app:lintDebug --console=plain
.\gradlew.bat :app:testDebugUnitTest --console=plain
.\gradlew.bat :app:compileDebugKotlin --console=plain
```

