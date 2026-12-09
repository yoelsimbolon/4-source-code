// Contoh query untuk demonstrasi di MongoDB Compass / mongosh
use db_pmb_unika

// 1. Semua pendaftar yang menunggu verifikasi
db.pendaftaran.find({ status: "DIAJUKAN" })

// 2. Gabungkan pendaftaran + biodata + prodi (referensi antardokumen dengan $lookup)
db.pendaftaran.aggregate([
  { $lookup: { from: "calonMahasiswa", localField: "calonMahasiswaId", foreignField: "userId", as: "biodata" } },
  { $lookup: { from: "programStudi", localField: "pilihan1Id", foreignField: "_id", as: "prodi" } },
  { $project: { noPendaftaran: 1, status: 1, nama: { $first: "$biodata.namaLengkap" }, prodi: { $first: "$prodi.nama" } } }
])

// 3. Jumlah pendaftar per status
db.pendaftaran.aggregate([{ $group: { _id: "$status", jumlah: { $sum: 1 } } }])

// 4. Dokumen yang ditolak beserta alasannya
db.dokumen.find({ statusVerifikasi: "DITOLAK" }, { jenis: 1, catatan: 1 })
