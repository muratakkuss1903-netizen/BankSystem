# BankSystem — Core Java Bankacılık Yönetim Uygulaması

`BankSystem`, Core Java ile katmanlı mimari prensipleri izlenerek geliştirilmiş konsol tabanlı bir bankacılık ve hesap yönetim uygulamasıdır. Proje; nesne yönelimli tasarım (OOP), özel istisna hiyerarşisi, jenerik depo (`Repository`) yapısı, dosya dışa aktarımı ve modern Java (`Stream API`, `Optional`, `record`, modern `switch`) özelliklerini uçtan uca bir araya getirir.

---

## Proje Mimarisi ve Paket Yapısı

```text
com.banka.sistem
├── app
│   ├── Main.java                       # Etkileşimli konsol menüsü ve uçtan uca test senaryoları
│   ├── TransactionSummaryExporter.java # İşlem geçmişini TXT ve CSV formatlarında dışa aktarma
│   └── FunctionalBankExercise.java     # Fonksiyonel arayüzler (Predicate, Function, Supplier, Consumer) alıştırması
├── exception
│   ├── BankException.java              # Temel uygulama istisnası
│   ├── AccountNotFoundException.java   # Hesap/müşteri bulunamama hatası
│   ├── InsufficientFundsException.java # Yetersiz bakiye / limit aşımı hatası
│   └── InvalidAccountOperationException.java # Geçersiz işlem veya parametre hatası
├── model
│   ├── Account.java                    # Soyut temel hesap sınıfı
│   ├── CheckingAccount.java            # Ek limit (overdraft) destekli vadesiz hesap
│   ├── SavingsAccount.java             # Minimum bakiye ve aylık faiz destekli vadeli hesap
│   ├── AccountStatus.java              # Hesap durumları (ACTIVE, FROZEN, CLOSED)
│   ├── Customer.java                   # Müşteri kaydı (record)
│   ├── TransactionRecord.java          # İşlem kaydı (record)
│   └── TransactionType.java            # İşlem türleri (DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT)
├── repository
│   ├── Repository.java                 # Jenerik CRUD arayüzü (Repository<T, ID>)
│   ├── InMemoryAccountRepository.java  # Bellek içi hesap deposu (Map + sıralı List)
│   ├── InMemoryCustomerRepository.java # Bellek içi müşteri deposu (Map + sıralı List)
│   └── TransactionHistory.java         # İşlem geçmişi (Deque ile son işlemler + kronolojik liste)
└── service
    ├── AccountService.java             # Hesap sorgulama, faiz işletme ve Stream tabanlı raporlama
    ├── CustomerService.java            # Müşteri yönetimi ve sıralama işlemleri
    └── TransactionService.java         # Para yatırma, çekme, transfer ve merkezi işlem kaydıÖne Çıkan Özellikler
Hesap Hiyerarşisi: CheckingAccount (ek limitli çekim) ve SavingsAccount (minimum bakiye koruması ve aylık faiz işletme).

Katmanlı Yapı ve Jenerik Depolar: Repository<T, ID> arayüzü üzerinden bellek içi depolar ve Deque (ArrayDeque) ile son işlemlere erişim.

Özel İstisna Yönetimi: BankException tabanlı özel hata sınıfları, çoklu catch blokları ve hata sarmalama (Exception Chaining).

Modern Java Özellikleri: record (Customer, TransactionRecord), Stream API (groupingBy, partitioningBy, summarizingDouble, flatMap), Optional ve modern switch.

Dosya Raporlama: TransactionSummaryExporter ile kronolojik .txt ve .csv raporları üretme (output/ dizini altında).

Konsol Menüsü Seçenekleri
1: Hesapları Listele (Numaraya Göre Sıralı)

2: Para Yatır

3: Para Çek

4: Hesaplar Arası Transfer

5: Aylık Faiz İşle (Vadeli Hesap)

6: Bakiye İstatistikleri ve Durum Raporu

7: Son İşlemler ve TXT/CSV Rapor Dışa Aktar

8: Tüm Haftalık Test ve Demo Senaryolarını Çalıştır

0: Çıkış

Gereksinimler ve Çalıştırma
JDK: Java 17 veya üzeri (projede JDK 26 ile test edilmiştir)

IDE: Eclipse IDE

Çalıştırma Adımları
Eclipse IDE'de BankSystem projesini açın.

src/com/banka/sistem/app/Main.java dosyasına sağ tıklayıp Run As -> Java Application seçeneğini tıklayın.

Console penceresindeki menüden 1–8 arasında bir seçenek girip Enter'a basın; çıkmak için 0 girin.

Rapor seçenekleri (7 veya 8) çalıştırıldığında üretilen TXT ve CSV dosyalarını proje kökündeki output/ klasöründe kontrol edin.# BankSystem
