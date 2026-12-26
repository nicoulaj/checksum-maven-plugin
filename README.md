# checksum-maven-plugin

[![Maven Central](https://img.shields.io/maven-central/v/io.github.nicoulaj/checksum-maven-plugin)](https://central.sonatype.com/artifact/io.github.nicoulaj/checksum-maven-plugin)
[![build](https://github.com/nicoulaj/checksum-maven-plugin/actions/workflows/build.yml/badge.svg)](https://github.com/nicoulaj/checksum-maven-plugin/actions/workflows/build.yml)
[![Coverage](https://codecov.io/gh/nicoulaj/checksum-maven-plugin/branch/master/graph/badge.svg)](https://codecov.io/gh/nicoulaj/checksum-maven-plugin)

**Compute project artifacts/dependencies/files checksum digests and output them to individual or summary files.**

The documentation is at <https://nicoulaj.github.io/checksum-maven-plugin>.

```xml
<plugin>
  <groupId>io.github.nicoulaj</groupId>
  <artifactId>checksum-maven-plugin</artifactId>
  <version>2.1.0</version>
  <executions>
    <execution>
      <goals>
        <goal>artifacts</goal>
      </goals>
    </execution>
  </executions>
</plugin>
```

Requires Java 17 and Maven 3.9 or later. For older versions, use `net.nicoulaj.maven.plugins:checksum-maven-plugin:1.11`.

- [Migrating from version 1](https://nicoulaj.github.io/checksum-maven-plugin/migrating-to-version-2.html)
- [Release notes](https://github.com/nicoulaj/checksum-maven-plugin/releases)
- [Contributing](CONTRIBUTING.md)
