# Jar Files Inventory — Ant to Maven Migration

This file was generated as part of the Ant→Maven migration to document all bundled
jar files previously committed to `WebContent/WEB-INF/lib/` and their Maven Central
replacements declared in `pom.xml`.

## Bundled Jars → Maven Central Mapping

| Local jar path | Maven Central coordinate | Status |
|---|---|---|
| `WebContent/WEB-INF/lib/spring/spring-webmvc-5.3.23.jar` | `org.springframework:spring-webmvc:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/spring/spring-web-5.3.23.jar` | `org.springframework:spring-web:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/spring/spring-core-5.3.23.jar` | `org.springframework:spring-core:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/spring/spring-context-5.3.23.jar` | `org.springframework:spring-context:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/spring/spring-beans-5.3.23.jar` | `org.springframework:spring-beans:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/spring/spring-aop-5.3.23.jar` | `org.springframework:spring-aop:5.3.23` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/mybatis/ibatis-sqlmap-2.3.0.jar` | `org.apache.ibatis:ibatis-sqlmap:2.3.4.726` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/log4j/log4j-1.2.17.jar` | `log4j:log4j:1.2.17` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/jackson/jackson-mapper-asl-1.9.13.jar` | `org.codehaus.jackson:jackson-mapper-asl:1.9.13` | ✅ Replaced by Maven dep — jar deleted |
| `WebContent/WEB-INF/lib/jackson/jackson-core-asl-1.9.13.jar` | `org.codehaus.jackson:jackson-core-asl:1.9.13` | ✅ Replaced by Maven dep — jar deleted |

## Notes

- **iBATIS version mismatch**: The local jar is `2.3.0` while Maven Central coordinates in
  `pom.xml` use `2.3.4.726`. After the Maven build succeeds the local jar is deleted.
  If compile errors relating to iBATIS symbols appear, revert that dependency to `system`
  scope pointing at the local jar.
- `deps-pom.xml` is a separate utility POM that downloads JDBC drivers; it is **not** an
  Ant build file and is retained as-is.
- All jars have been moved from the `WebContent/WEB-INF/lib/` subtree (now
  `src/main/webapp/WEB-INF/lib/`) to the Maven dependency model. No `system`-scope
  fallbacks were needed.
