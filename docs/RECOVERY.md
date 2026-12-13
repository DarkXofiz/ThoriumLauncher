# Kaynak Kurtarma Planı
APK, ZalithLauncher (`com.movtery.zalithlauncher`) türevidir; kodun büyük kısmı zaten herkese açıktır.
1. Upstream ZalithLauncher deposunu fork'layın (sürümü APK'daki ile eşleştirin).
2. `scripts/recover.sh ThoriumLauncher.apk` ile APK'yı jadx + apktool ile çözün (çıktı `recovered/`).
3. Yalnızca Thorium'a özgü kısımları (`thorium_*` kaynakları, `libthoriumguard.so` çağrıları, marka/tema) upstream ile karşılaştırıp (`diff -ru`) fork'a taşıyın.
4. Derlenebilir olunca `build.yml` ile doğrulayın.
Not: Dekompile edilen kod değişken adlarını kaybeder; upstream'den gelen kısımlar her zaman tercih edilmelidir.
