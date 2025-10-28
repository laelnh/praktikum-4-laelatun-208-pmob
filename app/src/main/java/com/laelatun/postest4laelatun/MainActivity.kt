package com.laelatun.postest4laelatun

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.laelatun.postest4laelatun.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AppDatabase
    private lateinit var dao: PendudukDao
    private lateinit var executor: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        executor = AppExecutor()
        database = AppDatabase.getDatabase(applicationContext)
        dao = database.pendudukDao()


        val adapterStatus = ArrayAdapter.createFromResource(
            this,
            R.array.status_pernikahan,
            android.R.layout.simple_spinner_item
        )
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = adapterStatus


        dao.getAllPenduduk().observe(this) { list ->
            if (!list.isNullOrEmpty()) {
                val tampilanList = ArrayList<String>()
                list.forEachIndexed { index, it ->
                    tampilanList.add(
                        "${index + 1}. ${it.nama} (${it.jenisKelamin}) - ${it.statusPernikahan}\n" +
                                "NIK: ${it.nik}\n" +
                                "Alamat: RT ${it.rt}/RW ${it.rw}, ${it.desa}, ${it.kecamatan}, ${it.kabupaten}\n"
                    )
                }

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    tampilanList
                )
                binding.lvPenduduk.adapter = adapter
                adapter.notifyDataSetChanged()
            } else {
                val adapterKosong = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    listOf("Belum ada data yang tersimpan")
                )
                binding.lvPenduduk.adapter = adapterKosong
            }
        }


        binding.btnSimpan.setOnClickListener {
            if (validasi()) {
                val data = Penduduk(
                    nik = binding.etNik.text.toString(),
                    nama = binding.etNama.text.toString(),
                    kabupaten = binding.etKabupaten.text.toString(),
                    kecamatan = binding.etKecamatan.text.toString(),
                    desa = binding.etDesa.text.toString(),
                    rt = binding.etRT.text.toString().toInt(),
                    rw = binding.etRW.text.toString().toInt(),
                    jenisKelamin = if (binding.rbL.isChecked) "Laki-Laki" else "Perempuan",
                    statusPernikahan = binding.spStatus.selectedItem.toString()
                )

                executor.diskIO.execute {
                    dao.insert(data)
                }

                Toast.makeText(this, "Data berhasil disimpan ✅", Toast.LENGTH_SHORT).show()
                resetInput()
            }
        }


        binding.btnReset.setOnClickListener {
            executor.diskIO.execute {
                dao.deleteAll()
            }
            Toast.makeText(this, "Semua data berhasil dihapus ❌", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validasi(): Boolean {
        if (binding.etNama.text.isEmpty() ||
            binding.etNik.text.isEmpty() ||
            binding.etKabupaten.text.isEmpty() ||
            binding.etKecamatan.text.isEmpty() ||
            binding.etDesa.text.isEmpty() ||
            binding.etRT.text.isEmpty() ||
            binding.etRW.text.isEmpty()
        ) {
            Toast.makeText(this, "Semua data harus diisi ⚠️", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun resetInput() {
        binding.etNama.text.clear()
        binding.etNik.text.clear()
        binding.etKabupaten.text.clear()
        binding.etKecamatan.text.clear()
        binding.etDesa.text.clear()
        binding.etRT.text.clear()
        binding.etRW.text.clear()
        binding.rbL.isChecked = true
        binding.spStatus.setSelection(0)
    }
}
