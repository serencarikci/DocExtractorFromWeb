# Legacy assessment

An early prototype attempted browser-based extraction (HtmlUnit / XPath).
It was incomplete, did not compile reliably, and mixed UI scraping with document download.

The active implementation replaces scraping with a Kentkart-style Java 8 servlet WAR:

- `Admin` loads `config.env`
- `Extractor` dispatches `?func=` operations
- Mock CRM samples enable local demos without external credentials

No customer data or credentials were retained from the prototype.
