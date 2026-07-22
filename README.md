# DocExtractorFromWeb

Kentkart-style **Java 8 / Maven WAR** for **Oracle WebLogic**. No frontend.

```bash
cd backend
mvn clean package
# Deploy Release/DocExtractorFromWeb.war to WebLogic
# http://localhost:7001/DocExtractorFromWeb?func=getversion
```

- `Admin` — `/` and `/Admin` (`getversion`, `getconfig`)
- `Extractor` — `/Extractor` (`getversion`, `getconfig`, `extract`, ...)
- Config: `config.env`
- WebLogic descriptor: `backend/WebContent/WEB-INF/weblogic.xml`
