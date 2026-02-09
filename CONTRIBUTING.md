# Contributing

Thanks for your interest in contributing to Simply Calendar.

## Getting Started

1. Fork the repository.
2. Create a feature branch from `main`.
3. Make your changes with tests when applicable.
4. Run local validation:
   - `./gradlew :app:assembleDebug`
   - `./gradlew :app:testDebugUnitTest`
5. Open a pull request.

## Development Guidelines

- Keep the app fully offline-only.
- Do not add network permissions or network SDKs.
- Do not add dangerous storage permissions.
- Preserve API 14 compatibility in runtime behavior.
- Keep dark theme and accessibility font behavior intact.

## Code Style

- Follow existing package layout and naming.
- Keep changes scoped and well-explained in commit messages.
- Add/update documentation in `docs/` when behavior changes.

## Pull Request Checklist

- [ ] Build passes (`assembleDebug`)
- [ ] Unit tests pass (`testDebugUnitTest`)
- [ ] No forbidden permissions added
- [ ] Docs updated for user-visible or architectural changes

## License

By contributing, you agree your contributions are licensed under Apache-2.0.
