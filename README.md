
## Javadoc

Dokumentasi API ada di folder `docs/` (buka `docs/index.html`). Untuk membuat ulang
dari seluruh source Java di PowerShell (gunakan JDK 21 dan JavaFX SDK sesuai konfigurasi proyek):

```powershell
$sources = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javadoc -encoding UTF-8 -d docs -sourcepath src `
  -doctitle "Sistem Antrian Poliklinik" -windowtitle "Sistem Antrian Poliklinik" `
  -classpath ".;lib\*;C:\javafx-sdk-21.0.12\lib\*" `
  $sources
```

Di IntelliJ IDEA: *Tools > Generate JavaDoc*.

Skenario uji tambahan (Singleton, antrian kosong, urutan FIFO): `java -cp out DemoSkenario`.
