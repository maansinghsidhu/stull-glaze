# Kebijakan Privasi — StullGlaze

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontak:** support@northfieldsoftware.co.uk

## 1. Data Studio Lokal-Pertama
StullGlaze bekerja 100% offline. Resep glasir, bahan oksida kustom, log pembakaran tungku, dan referensi foto ubin uji Anda tetap berada di penyimpanan perangkat lokal (Room & DataStore). Foto ubin uji yang dipilih menggunakan Pemilih Foto Android tanpa izin.

## 2. Sinkronisasi Cloud Opsional & Masuk Google
Jika Anda memilih untuk masuk dengan Google (opsional, di dalam Pengaturan Studio), identitas Autentikasi Firebase Anda dicakup ke penyewa khusus `stull-glaze-qsq93` dan disinkronkan secara ketat ke catatan `/users/{uid}` pribadi Anda di dalam database Cloud Firestore `stull-glaze`. Anda dapat keluar atau mengekspor data kapan saja.

## 3. Inspeksi Cacat AI Opsional
Ketika pengguna Studio Pro meminta analisis ubin uji Gemini 2.5 Flash melalui Firebase AI Logic, hanya gambar ubin uji yang dipilih dan ringkasan UMF glasir yang dikirim untuk analisis tersebut. Tidak ada telemetri latar belakang, SDK iklan, atau pelacak pihak ketiga yang disertakan.

## 4. Pembelian
Langganan dalam aplikasi dan pembukaan kunci seumur hidup diproses secara aman oleh Google Play Billing (`com.northfield.stullglaze`). Northfield Software LTD tidak menyimpan nomor kartu pembayaran.
