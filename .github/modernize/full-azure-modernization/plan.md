# Full Azure Modernization Plan

## Technical Framework

- **Primary language**: Java (detected JDK 21)
- **Target Java runtime**: Java 25 (LTS)
- **Build tool**: Maven (Jakarta EE student-web-app currently uses Ant — converted to Maven in this plan)
- **Frameworks**: Spring Boot / Spring (asset-manager, mi-sql-public-demo, rabbitmq-sender, todo-web-api-use-oracle-db), Jakarta EE on Open Liberty (jakarta-ee/student-web-app)
- **Assessment source**: AppCAT (`.github/modernize/assessment/reports/report-20260623110216/report.json`) — 18 issues, 49 incidents, ~223 effort points; domains: java-upgrade, cloud-readiness
- **Authentication default**: Managed Identity (passwordless) wherever the target Azure service supports it; remaining secrets stored in Azure Key Vault
- **Rulebook**: None found (`.github/modernize/rulebook/` absent) — no organizational constraints applied

## Overview

This plan modernizes the `java-migration-copilot-samples` workspace to run on Azure managed
services. It first upgrades the Java runtime to Java 25, then migrates each module's external
dependencies (object storage, messaging, databases, email, logging) to Azure equivalents,
removes hardcoded credentials in favor of Azure Key Vault and Managed Identity, standardizes
the Jakarta EE build on Maven, and finishes with a dependency CVE scan and remediation.

The plan contains **13 tasks**: 1 runtime upgrade, 11 transform tasks, and 1 security task.
The upgrade task runs first; all transform tasks depend on it. The credential and security
tasks run after the service migrations so they operate on final dependency and configuration
state. Detailed, per-task requirements and success criteria are tracked in
`.metadata/tasks.json`.

## Migration Impact Summary

| Application | Original Service | New Azure Service | Authentication | Comments |
| --- | --- | --- | --- | --- |
| All modules | Java 21 | Java 25 (LTS) | N/A | Runtime upgrade only; no framework upgrade |
| asset-manager | AWS S3 | Azure Blob Storage | Managed Identity | Web + worker object storage |
| asset-manager | AWS region config | Azure region config | N/A | Replaces AWS region settings |
| asset-manager, rabbitmq-sender | RabbitMQ (AMQP) | Azure Service Bus | Managed Identity | Spring messaging |
| asset-manager | PostgreSQL | Azure DB for PostgreSQL Flexible | Managed Identity | Web + worker datasource |
| mi-sql-public-demo | SQL Server | Azure SQL Database | Managed Identity | Passwordless datasource |
| todo-web-api-use-oracle-db | Oracle Database | Azure DB for PostgreSQL | Managed Identity | SQL + driver conversion |
| jakarta-ee/student-web-app | MySQL (Open Liberty JNDI) | Azure DB for MySQL | Managed Identity | Datasource + JNDI rework |
| jakarta-ee/student-web-app | JavaMail (SMTP) | Azure Communication Services Email | Managed Identity | Email delivery |
| jakarta-ee/student-web-app | File logging (log4j) | Azure Monitor Logs (console) | N/A | Console output collected by Monitor |
| asset-manager, jakarta-ee | Hardcoded credentials | Azure Key Vault | Managed Identity | Secrets externalized |
| jakarta-ee/student-web-app | Ant build | Maven build | N/A | Optional; standardizes tooling |
| All modules | Dependencies | Patched dependencies | N/A | CVE scan and remediation |

## Open Questions & Questionnaire

The interactive questionnaire/clarification step was not available in this session, so the
following items were resolved with best-effort defaults. Review before execution:

1. **Java 25 vs. Spring Boot compatibility** — The upgrade targets Java 25 per the assessment
   (`azure-java-version-02000`). Java 25 generally requires Spring Boot 4.x / Spring Framework
   7.x. If the Spring modules are on Spring Boot 3.x, the runtime upgrade may require a
   framework upgrade that is intentionally out of scope here. **Default**: upgrade JDK only; if
   compilation fails on Java 25 due to framework limits, a follow-up Spring upgrade plan will be
   needed.
2. **Jakarta EE MySQL authentication** — Passwordless/Managed Identity support on Open Liberty
   for Azure Database for MySQL is limited. **Default**: prefer Managed Identity; otherwise
   externalize credentials to Azure Key Vault (task 011).
3. **Ant → Maven conversion (task 012)** — Flagged optional by the assessment
   (`ant-build-tool-00001`). **Default**: included, because the Azure modernization tooling and
   the other modules assume Maven. Remove this task if the Ant build must be retained.
4. **Configuration externalization** — `localhost` JDBC/host references
   (`localhost-jdbc-00002`, `localhost-00004`) and Spring restricted-config findings
   (`spring-boot-to-azure-restricted-config-01000`) are addressed as part of the corresponding
   database, storage, and messaging migration tasks rather than as standalone tasks.
5. **Deployment** — No deployment task is included; this plan covers code modernization only.
