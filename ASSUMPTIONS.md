- I selettori sono euristiche su markup osservato, non su specifica: `Scraper` va
  adattato quando il sito cambia. È l'unico punto fragile del progetto.
- `episodes()` ricava gli episodi dalla pagina watch cercando `episode_id`:
  funziona per le serie, restituisce lista vuota per i film (che quindi
  mostrano il pulsante "Riproduci" diretto).
- Nessun login: i titoli premium falliranno in risoluzione con errore esplicito.
- Il retry in `CatalogRepository.resolve` usa `Thread.sleep` perché gira già
  dentro `withContext(IO)`.
- Nessun download offline, nessuna cache delle immagini su disco oltre a Coil.