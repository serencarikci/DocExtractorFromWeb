# DocExtractorFromWeb

Kentkart-style **Java 8 / Maven WAR** for **Oracle WebLogic**. No frontend.

```bash
cd backend
mvn clean package
```

- `Admin` — `/` and `/Admin` (`getversion`, `getconfig`)
- `Extractor` — `/Extractor` (`getversion`, `getconfig`, `extract`, ...)
- Config: copy `backend/resources/config.env.example` → `config.env` (real `config.env` is gitignored)
- WebLogic descriptor: `backend/WebContent/WEB-INF/weblogic.xml`
