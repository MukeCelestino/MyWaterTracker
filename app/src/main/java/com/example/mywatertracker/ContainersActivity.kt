package com.example.mywatertracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mywatertracker.databinding.ActivityContainersBinding
import com.example.mywatertracker.databinding.DialogContainerBinding
import kotlinx.coroutines.launch

/** Manage the bottles, cups and glasses you drink from. */
class ContainersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContainersBinding
    private val containers = mutableListOf<ContainerEntity>()
    private val dao get() = (application as WaterApplication).db.containerDao()
    private val appScope get() = (application as WaterApplication).appScope

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContainersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val adapter = Adapter()
        binding.containerList.layoutManager = LinearLayoutManager(this)
        binding.containerList.adapter = adapter
        binding.addContainer.setOnClickListener { showDialog(null) }

        lifecycleScope.launch {
            dao.getAll().collect { list ->
                containers.clear()
                containers.addAll(list)
                binding.emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                adapter.notifyDataSetChanged()
            }
        }
    }

    /** Add (existing == null) or edit/delete a container. */
    private fun showDialog(existing: ContainerEntity?) {
        val form = DialogContainerBinding.inflate(LayoutInflater.from(this))
        if (existing != null) {
            form.nameInput.setText(existing.name)
            form.sizeInput.setText(Volume.number(existing.volumeMl))
        }
        form.sizeLayout.hint = "Size (${Volume.unit.label})"
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) "New container" else "Edit container")
            .setView(form.root)
            .setPositiveButton("Save", null) // set below so invalid input keeps the dialog open
            .setNegativeButton("Cancel", null)
        if (existing != null) builder.setNeutralButton("Delete", null)
        val dialog = builder.create()
        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = form.nameInput.text.toString().trim()
            val size = form.sizeInput.text.toString().toDoubleOrNull()
            form.nameLayout.error = if (name.isEmpty()) "Give it a name" else null
            form.sizeLayout.error = if (size == null || size <= 0) "Enter a size above 0" else null
            if (name.isEmpty() || size == null || size <= 0) return@setOnClickListener

            val ml = Volume.toMl(size)
            appScope.launch {
                if (existing == null) dao.insert(ContainerEntity(name, ml))
                else dao.update(existing.copy(name = name, volumeMl = ml))
            }
            dialog.dismiss()
        }
        if (existing != null) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Delete ${existing.name}?")
                    .setMessage("Past entries keep their name and amount.")
                    .setPositiveButton("Delete") { _, _ ->
                        appScope.launch { dao.delete(existing) }
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private inner class Adapter : RecyclerView.Adapter<Adapter.Holder>() {
        inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.containerName)
            val size: TextView = view.findViewById(R.id.containerSize)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_container, parent, false)
        )

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val c = containers[position]
            holder.name.text = c.name
            holder.size.text = Volume.format(c.volumeMl)
            holder.itemView.setOnClickListener { showDialog(c) }
        }

        override fun getItemCount() = containers.size
    }
}
