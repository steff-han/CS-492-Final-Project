package com.example.cs492finalproject.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

@Composable
fun RecyclerViewList(
    adapter: RecyclerView.Adapter<*>,
    modifier: Modifier = Modifier,
    layoutManager: (Context) -> RecyclerView.LayoutManager = { LinearLayoutManager(it) },
) {
    AndroidView(
        factory = { context ->
            RecyclerView(context).apply {
                this.layoutManager = layoutManager(context)
                this.adapter = adapter
            }
        },
        update = { recyclerView ->
            if (recyclerView.adapter !== adapter) recyclerView.adapter = adapter
        },
        modifier = modifier,
    )
}
