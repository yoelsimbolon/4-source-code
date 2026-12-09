// Jalankan di mongosh (MongoDB Compass > tab "MONGOSH"):  load("init_db_pmb_unika.js")
// Membuat database db_pmb_unika, 7 collection, dan index. Data awal diisi otomatis oleh aplikasi (DataSeeder).
db = db.getSiblingDB("db_pmb_unika");

["users", "calonMahasiswa", "programStudi", "pendaftaran", "dokumen", "seleksi", "pengumuman"]
  .forEach(c => { if (!db.getCollectionNames().includes(c)) db.createCollection(c); });

db.users.createIndex({ username: 1 }, { unique: true });
db.users.createIndex({ email: 1 }, { unique: true });
db.calonMahasiswa.createIndex({ userId: 1 }, { unique: true });
db.programStudi.createIndex({ kode: 1 }, { unique: true });
db.pendaftaran.createIndex({ noPendaftaran: 1 }, { unique: true });
db.pendaftaran.createIndex({ calonMahasiswaId: 1 });
db.dokumen.createIndex({ pendaftaranId: 1 });
db.seleksi.createIndex({ pendaftaranId: 1 }, { unique: true });

print("db_pmb_unika siap: " + db.getCollectionNames().join(", "));
