# Jolt Release Process

This document describes how to create and publish a new release of Jolt.

## Pre-Release Checklist

Before creating a release, ensure:

- [ ] All tests pass locally (`mvn clean test`)
- [ ] Examples build successfully
- [ ] Documentation is up to date
- [ ] CHANGELOG.md is updated with all changes
- [ ] VERSION file reflects the new version
- [ ] pom.xml version is updated
- [ ] Jolt.java version string is updated

## Version Numbering

Jolt follows [Semantic Versioning](https://semver.org/):

- **MAJOR** version for incompatible API changes
- **MINOR** version for new functionality in a backwards compatible manner
- **PATCH** version for backwards compatible bug fixes

Current version: `0.2.0`

## Release Steps

### 1. Update Version Numbers

Update the version in these files:

```bash
# Update pom.xml
vim pom.xml  # Change <version>0.2.0</version>

# Update VERSION file
echo "0.2.0" > VERSION

# Update Jolt.java
vim src/main/java/com/jolt/Jolt.java  # Change version string

# Update GitHub Actions workflows
find .github/workflows -name "*.yml" -exec sed -i 's/jolt-0.1.0/jolt-0.2.0/g' {} +
```

### 2. Update CHANGELOG.md

Add release date and finalize changes:

```markdown
## [0.2.0] - 2025-01-15

### Added
- (list all new features)

### Changed
- (list all changes)

### Fixed
- (list all bug fixes)
```

### 3. Commit Changes

```bash
git add -A
git commit -m "chore: prepare release v0.2.0"
git push origin main
```

### 4. Create Git Tag

```bash
# Create annotated tag
git tag -a v0.2.0 -m "Release v0.2.0"

# Push tag to GitHub
git push origin v0.2.0
```

### 5. GitHub Actions Automation

Once the tag is pushed, GitHub Actions will automatically:

1. **Build JARs**
   - Compile with Maven on all platforms
   - Create uber-JAR with dependencies
   - Upload as artifact

2. **Build Native Images**
   - Compile with GraalVM on Linux, macOS, and Windows
   - Create platform-specific executables
   - Upload as artifacts

3. **Create GitHub Release**
   - Create release from tag
   - Attach all artifacts (JAR + native executables)
   - Generate release notes from commits

### 6. Verify Release

After GitHub Actions completes:

1. Go to https://github.com/jolt-build/jolt/releases
2. Verify the release was created
3. Download and test the JAR:
   ```bash
   java -jar jolt-0.2.0-jar-with-dependencies.jar --version
   ```
4. Download and test native executable:
   ```bash
   chmod +x jolt-linux-amd64
   ./jolt-linux-amd64 --version
   ```

### 7. Update Documentation Site (if applicable)

If you have a documentation website:

```bash
cd docs
# Update version references
# Deploy to GitHub Pages
```

### 8. Announce Release

Announce the release on:

- GitHub Discussions
- Project README (update "Latest Release" badge)
- Social media / dev.to / Reddit (if applicable)
- Email list (if applicable)

## Manual Release (Fallback)

If GitHub Actions fails, create release manually:

### Build JARs

```bash
mvn clean package
```

Artifacts created:
- `target/jolt-0.2.0.jar` - Basic JAR
- `target/jolt-0.2.0-jar-with-dependencies.jar` - Uber-JAR (use this)

### Build Native Images

#### Linux

```bash
mvn -Pnative native:compile
# Creates: target/jolt
```

#### macOS

```bash
mvn -Pnative native:compile
# Creates: target/jolt
```

#### Windows

```powershell
mvn -Pnative native:compile
# Creates: target\jolt.exe
```

### Create GitHub Release Manually

1. Go to https://github.com/jolt-build/jolt/releases/new
2. Choose tag: `v0.2.0`
3. Release title: `Jolt v0.2.0`
4. Description: Copy from CHANGELOG.md
5. Attach files:
   - `jolt-0.2.0-jar-with-dependencies.jar`
   - `jolt-linux-amd64` (renamed from `jolt`)
   - `jolt-macos-amd64` (renamed from `jolt`)
   - `jolt-windows-amd64.exe` (renamed from `jolt.exe`)
6. Click "Publish release"

## Distribution Channels

### Homebrew (Future)

Create Homebrew formula:

```ruby
class Jolt < Formula
  desc "⚡ Lightning-fast build tool for Java"
  homepage "https://github.com/jolt-build/jolt"
  url "https://github.com/jolt-build/jolt/releases/download/v0.2.0/jolt-0.2.0-jar-with-dependencies.jar"
  sha256 "..." # Calculate with: shasum -a 256 jolt-0.2.0-jar-with-dependencies.jar
  version "0.2.0"

  depends_on "openjdk@21"

  def install
    libexec.install "jolt-0.2.0-jar-with-dependencies.jar"
    bin.write_jar_script libexec/"jolt-0.2.0-jar-with-dependencies.jar", "jolt"
  end

  test do
    system "#{bin}/jolt", "--version"
  end
end
```

### SDKMAN (Future)

Submit to SDKMAN:

1. Create vendor account: https://vendors.sdkman.io/
2. Submit Jolt as new candidate
3. Provide release URLs and metadata

### Docker Hub (Future)

Build and push Docker image:

```bash
docker build -t jolt/jolt:0.2.0 .
docker tag jolt/jolt:0.2.0 jolt/jolt:latest
docker push jolt/jolt:0.2.0
docker push jolt/jolt:latest
```

## Post-Release Tasks

After release:

1. [ ] Update main branch version to next development version (e.g., 0.3.0-SNAPSHOT)
2. [ ] Create milestone for next version
3. [ ] Move incomplete issues to next milestone
4. [ ] Update project board
5. [ ] Monitor issues for release-related bugs

## Hotfix Releases

For urgent bug fixes:

1. Create hotfix branch from release tag:
   ```bash
   git checkout -b hotfix/v0.2.1 v0.2.0
   ```

2. Make fixes and commit

3. Update version to 0.2.1

4. Create tag and release as normal

5. Merge hotfix back to main:
   ```bash
   git checkout main
   git merge hotfix/v0.2.1
   git push origin main
   ```

## Rollback Procedure

If a release has critical issues:

1. Mark release as "pre-release" on GitHub
2. Add warning to release notes
3. Create hotfix or new version immediately
4. Communicate issue to users

## Release Checklist Template

Use this checklist for each release:

```markdown
## Release v0.X.0 Checklist

### Pre-Release
- [ ] All tests passing
- [ ] Examples verified
- [ ] Version numbers updated (pom.xml, VERSION, Jolt.java)
- [ ] CHANGELOG.md finalized
- [ ] Documentation updated

### Release
- [ ] Changes committed
- [ ] Tag created and pushed
- [ ] GitHub Actions succeeded
- [ ] Artifacts verified

### Post-Release
- [ ] Release announced
- [ ] Documentation site updated
- [ ] Next version milestone created
- [ ] Issues triaged
```

## Contact

For questions about the release process, open an issue or discussion on GitHub.
