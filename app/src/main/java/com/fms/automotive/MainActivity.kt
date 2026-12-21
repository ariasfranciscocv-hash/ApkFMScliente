package com.fms.automotive

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.ChipGroup
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var chipGroupFilters: ChipGroup
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var textEmpty: TextView

    private lateinit var adapter: SolicitudAdapter
    private var allSolicitudes = listOf<SolicitudModel>()
    private var currentFilter = "TODAS"
    private var snapshotListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.topAppBar)
        chipGroupFilters = findViewById(R.id.chipGroupFilters)
        recyclerView = findViewById(R.id.recyclerViewSolicitudes)
        progressBar = findViewById(R.id.progressBar)
        textEmpty = findViewById(R.id.textEmpty)

        setSupportActionBar(toolbar)

        adapter = SolicitudAdapter(emptyList()) { solicitud ->
            val intent = Intent(this, OrdenDetailActivity::class.java).apply {
                putExtra("FOLIO", solicitud.folio)
            }
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        setupChips()
        listenToFirestore()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_config_whatsapp) {
            startActivity(Intent(this, ConfigWhatsAppActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroy() {
        snapshotListener?.remove()
        super.onDestroy()
    }

    private fun setupChips() {
        chipGroupFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipAll -> {
                    currentFilter = "TODAS"
                    filterAndDisplay()
                }
                R.id.chipQuotes -> {
                    currentFilter = "COTIZACION"
                    filterAndDisplay()
                }
                R.id.chipDiagnoses -> {
                    currentFilter = "DIAGNOSTICO"
                    filterAndDisplay()
                }
            }
        }
    }

    private fun listenToFirestore() {
        progressBar.visibility = View.VISIBLE
        try {
            val db = FirebaseFirestore.getInstance()
            snapshotListener = db.collection("solicitudes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    progressBar.visibility = View.GONE
                    if (error != null) {
                        textEmpty.text = "Error al cargar solicitudes"
                        textEmpty.visibility = View.VISIBLE
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val list = mutableListOf<SolicitudModel>()
                        for (doc in snapshot.documents) {
                            val model = doc.toObject(SolicitudModel::class.java)
                            if (model != null) {
                                list.add(model)
                            }
                        }
                        allSolicitudes = list
                        filterAndDisplay()
                    }
                }
        } catch (e: Exception) {
            progressBar.visibility = View.GONE
            textEmpty.text = "Error de conexión"
            textEmpty.visibility = View.VISIBLE
        } finally {
            // Safe completion block for America/Mexico_City operations
            if (snapshotListener == null) {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun filterAndDisplay() {
        val filtered = when (currentFilter) {
            "COTIZACION" -> allSolicitudes.filter { it.tipo.contains("cotizacion", ignoreCase = true) }
            "DIAGNOSTICO" -> allSolicitudes.filter { it.tipo.contains("diagnostico", ignoreCase = true) }
            else -> allSolicitudes
        }

        adapter.updateList(filtered)
        if (filtered.isEmpty()) {
            textEmpty.text = "No hay solicitudes en esta categoría"
            textEmpty.visibility = View.VISIBLE
        } else {
            textEmpty.visibility = View.GONE
        }
    }
}
