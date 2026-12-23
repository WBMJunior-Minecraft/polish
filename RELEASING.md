# Releasing

Releases are built and published by `.github/workflows/release.yml`, which calls the
shared release workflow in [WBMJunior-Minecraft/mod-workflows](https://github.com/WBMJunior-Minecraft/mod-workflows).

## Once: the Modrinth project and token

1. The Modrinth project `polish` has to exist before the first release. The workflow
   uploads versions to it; it doesn't create the project or write its description. The
   description is kept in [MODRINTH.md](MODRINTH.md): paste everything below its line.
2. The `MODRINTH_TOKEN` secret (a Modrinth token with the **Create versions** scope) is set
   once for the whole WBMJunior-Minecraft organization, so this repo needs nothing added.

Without the token, releases still get built and attached to a GitHub release, and the
Modrinth step only does a dry run that lists what it would upload. To pause uploads, add
the Actions variable `MODRINTH_PUBLISH` with the value `false`.

## Each release

1. Set `version=` in `gradle.properties` and add a `## <version>` section to `CHANGELOG.md`.
2. Merge to `main`, then tag that commit. Without a local copy of the repo:

   ```
   gh api -X POST repos/WBMJunior-Minecraft/polish/git/refs -f ref=refs/tags/v1.0.0 -f sha="$(gh api repos/WBMJunior-Minecraft/polish/commits/main --jq .sha)"
   ```

The workflow then waits for the Build workflow on that commit to pass (it builds every
26.x line on both loaders and runs the in-game checks on Fabric for each), takes its 8 jars,
makes the GitHub release, and uploads each jar to Modrinth as its own version, for example
`1.0.0+26.4-fabric`. The 26.1 jar is listed for 26.1, 26.1.1 and 26.1.2, and the 26.4 jar
for 26.4 and 26.4.1. Versions already on Modrinth are skipped, so a failed run can be
re-run.

Polish needs no other mod, so no dependencies are listed. Mod Menu is optional on Fabric.

A tag like `v1.1.0-beta.1` is published as beta on Modrinth and as a pre-release on GitHub.

## Adding a Minecraft version

Add `versions/<mc>.properties`; if game code moved, add a variant folder under
`common/src/compat/<area>/` (and `neoforge/src/compat` or `fabric/src/gametestCompat` where
needed) and pick it in that module's build file. Add the version to the matrix in
`build.yml`, then raise `expected_jars` in `release.yml` by 2.
