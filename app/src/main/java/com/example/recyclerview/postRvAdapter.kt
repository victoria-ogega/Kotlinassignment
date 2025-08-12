package com.example.recyclerview

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.recyclerview.viewPostActivity
import com.example.recyclerview.Post
import com.example.recyclerview.R

class postRvAdapter (val context: Context, val posts:List<Post>): RecyclerView.Adapter<PostsViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostsViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.post_list_item,parent,false)
        return PostsViewHolder(itemView)
    }

    override fun getItemCount(): Int {
//        Log.d("AdapterDebug", "getItemCount:${posts.size}")
        return posts.size
    }

    override fun onBindViewHolder(holder: PostsViewHolder, position: Int) {
        val currentPost = posts[position]
        Log.d("AdapterDebug", "Binding post: ${currentPost.title}")
        holder.tvTitle?.text = currentPost.title
        holder.tvBody?.text =  currentPost.body
        holder.tvId?.text =  currentPost.id.toString()
        holder.cvPosts?.setOnClickListener{
            val intent = Intent(context, viewPostActivity::class.java)
            intent.putExtra("POST_ID", currentPost.id)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}

class PostsViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
    val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
    val tvBody = itemView.findViewById<TextView>(R.id.tvBody)
    val tvId = itemView.findViewById<TextView>(R.id.tvId)
    val cvPosts = itemView.findViewById<CardView>(R.id.cvPosts)
}

