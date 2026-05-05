package com.example.jabalnafusa.data

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.jabalnafusa.viewmodel.ProductViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.jabalnafusa.R
import com.example.jabalnafusa.ui.ProductAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch



class ProductListActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        adapter = ProductAdapter()

        val recycler = findViewById<RecyclerView>(R.id.recyclerView)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        adapter.submitList(viewModel.products)
    }
}