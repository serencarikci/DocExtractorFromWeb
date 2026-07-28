# DocExtractorFromWeb

Java 8 Maven WAR for **Oracle WebLogic Server**.

## WEB-INF

- `WebContent/WEB-INF/web.xml` — servlet definitions
- `WebContent/WEB-INF/weblogic.xml` — context-root and classloader preferences

## Build (WebLogic WAR)

```bash
cd backend
mvn clean package
```

Artifact:

```text
Release/DocExtractorFromWeb.war
```

Deploy this WAR to WebLogic (Admin Console or `weblogic.Deployer`).  
Default listen port example: `7001`.

## Endpoints

| URL | Servlet |
|-----|---------|
| `http://localhost:7001/DocExtractorFromWeb?func=getversion` | Admin (`/`) |
| `http://localhost:7001/DocExtractorFromWeb?func=getconfig` | Admin (`/`) |
| `http://localhost:7001/DocExtractorFromWeb/Admin?func=getversion` | Admin |
| `http://localhost:7001/DocExtractorFromWeb/Admin?func=getconfig` | Admin |
| `http://localhost:7001/DocExtractorFromWeb/Extractor?func=getversion` | Extractor |
| `http://localhost:7001/DocExtractorFromWeb/Extractor?func=getconfig` | Extractor |
| `http://localhost:7001/DocExtractorFromWeb/Extractor?func=extract&resource_type=contact&resource_id=10002` | Extractor |

## Config

- Template: `resources/config.env.example` (first-run bootstrap + developer copy source)
- Real file: copy example to runtime `config.env` (gitignored, not packaged into the WAR)

## Logging (Log4j2)

- Config: `resources/log4j2.xml`
- Classes: `AppLog` → `Log/app.log`, `AccessLog` → `Log/access.log`
- Levels: `debug` / `info` / `error`
- Directory: `{user.dir}/DocExtractorFromWeb/Log` (WebLogic process working directory)

## Optional local Jetty

```bash
mvn -Pjetty jetty:run
```
