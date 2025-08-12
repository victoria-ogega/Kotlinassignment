package com.example.recyclerview

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class commentsRvAdapter<ViewGroup : Any>(
    private var commentsList: List<Comment>
) : RecyclerView.Adapter<commentsRvAdapter.CommentViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): Any {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.comment_list_item, parent, false)
        return CommentViewHolder(itemView)
    }

    override fun getItemCount(): Int = commentsList.size

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        if (position < 0 || position >= commentsList.size) {
            return
        }
        val currentComment = commentsList[position]
        holder.tvName.text = currentComment.name
        holder.tvEmail.text = currentComment.email
        holder.tvBody.text = currentComment.body
    }

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvCommentName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvCommentEmail)
        val tvBody: TextView = itemView.findViewById(R.id.tvCommentBody)
    }

    fun updateComments(newComments: List<Comment>) {
        commentsList = newComments
        notifyDataSetChanged()
    }
}