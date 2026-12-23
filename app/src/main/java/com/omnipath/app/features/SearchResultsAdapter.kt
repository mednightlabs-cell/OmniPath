package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView

/**
 * v40 (item 4): the Search tab's results recycle through a RecyclerView instead of eagerly inflating
 * every card into a LinearLayout. One view type per entity type (ORG / CON / DRG) so organism and
 * entity cards pool separately. Cards are built by the existing organismCard()/entityCard() builders,
 * so bookmarking, compare selection and tap-to-open are identical. The 200-result cap and paging are
 * handled by the caller (showSearchResults), unchanged.
 */
internal class SearchResultsAdapter(
    private val activity: MainActivity
) : RecyclerView.Adapter<SearchResultsAdapter.Holder>() {

    class Holder(val frame: FrameLayout) : RecyclerView.ViewHolder(frame)

    private val items = mutableListOf<HomeItem>()

    private fun typeOf(item: HomeItem): String =
        if (item.org != null) "ORG" else (item.row?.type ?: "CON")

    fun submit(newItems: List<HomeItem>) {
        items.clear(); items.addAll(newItems); notifyDataSetChanged()
    }

    fun append(more: List<HomeItem>) {
        if (more.isEmpty()) return
        val start = items.size
        items.addAll(more)
        notifyItemRangeInserted(start, more.size)
    }

    override fun getItemViewType(position: Int): Int = when (typeOf(items[position])) {
        "ORG" -> 0
        "DRG" -> 2
        else -> 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(FrameLayout(activity).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        })

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.frame.removeAllViews()
        val card = item.org?.let { activity.organismCard(it) } ?: activity.entityCard(item.row!!)
        holder.frame.addView(card, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(activity.dp(4), activity.dp(6), activity.dp(4), activity.dp(6))
        })
    }

    override fun getItemCount(): Int = items.size
}
