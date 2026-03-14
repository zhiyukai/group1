package com.ai.group1

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ai.group1.activity.CureActivity
import com.ai.group1.base.ViewBindingActivity
import com.ai.group1.common.Constants
import com.ai.group1.databinding.ActivityMainBinding
import com.ai.group1.databinding.ItemEmotionBinding

class MainActivity : ViewBindingActivity<ActivityMainBinding>() {
    override fun onCreateBinding(savedInstanceState: Bundle?): ActivityMainBinding {
        return ActivityMainBinding.inflate(layoutInflater)
    }

    override fun ActivityMainBinding.onViewCreated() {
        val emotions = listOf(
            "自我怀疑",
            "迷失方向",
            "回忆侵袭",
            "情绪反复",
            "爱已离场",
            "短暂平静",
            "不甘放手",
            "孤单寂寞",
            "接受现实"
        )

        val itemSize = resources.displayMetrics.widthPixels / 3
        val adapter = EmotionAdapter(emotions, itemSize) { text ->
            Constants.selectPrompt = text
            Toast.makeText(this@MainActivity, text, Toast.LENGTH_SHORT).show()
        }

        rv.layoutManager = GridLayoutManager(this@MainActivity, 3)
        rv.adapter = adapter
        rv.setHasFixedSize(true)

        tvEnterEnergy.setOnClickListener {
            //Toast.makeText(this@MainActivity, "进入能量重塑", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@MainActivity, CureActivity::class.java))
        }
    }

    private class EmotionAdapter(
        private val items: List<String>,
        private val itemSize: Int,
        private val onItemClick: (String) -> Unit
    ) : RecyclerView.Adapter<EmotionAdapter.ViewHolder>() {

        private var selectedPosition: Int = 1

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemEmotionBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val text = items[position]
            val selected = position == selectedPosition
            Constants.selectPrompt = items[selectedPosition]
            holder.bind(text, selected, itemSize)
            holder.itemView.setOnClickListener {
                val previous = selectedPosition
                selectedPosition = position
                if (previous != selectedPosition) {
                    notifyItemChanged(previous)
                }
                notifyItemChanged(selectedPosition)
                onItemClick(text)
            }
        }

        override fun getItemCount(): Int = items.size

        class ViewHolder(
            private val binding: ItemEmotionBinding
        ) : RecyclerView.ViewHolder(binding.root) {
            fun bind(text: String, selected: Boolean, itemSize: Int) {
                binding.tvEmotion.text = text
                updateSquareSize(binding.ivItemBg, itemSize)
                updateSquareSize(binding.tvEmotion, itemSize)
                binding.ivItemBg.setBackgroundResource(
                    if (selected) R.drawable.select_bg_1 else R.drawable.un_select_bg_1
                )
            }

            private fun updateSquareSize(view: View, size: Int) {
                val params = view.layoutParams
                params.width = size
                params.height = size
                view.layoutParams = params
            }
        }
    }
}