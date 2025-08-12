package com.example.recyclerview

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recyclerview.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class viewPostActivity : AppCompatActivity() {


    private var postId: Int = -1 // Initialize with a default/invalid value
    private lateinit var rvComments: RecyclerView
    private lateinit var tvPostTitle: TextView
    private lateinit var tvPostBody: TextView
    private lateinit var commentsAdapter: commentsRvAdapter<Any?>


    companion object {
        private const val TAG = "ViewPostActivity" // For logging
    }


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_post)
        tvPostTitle = findViewById(R.id.tvPostTitle)
        tvPostBody = findViewById(R.id.tvPostBody)
        rvComments = findViewById(R.id.rvComments)


        val mainLayout = findViewById<ViewGroup>(R.id.main)
        if (mainLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        } else {
            Log.w(TAG, "R.id.main view not found, cannot apply window insets padding.")
        }


        intent?.extras?.let {
            postId = it.getInt("POST_ID", -1) // Provide a default value if not found
        }


        if (postId == -1) {
            Toast.makeText(this, "Error: Post ID not found.", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Post ID was not passed to ViewPostActivity or is invalid.")
            finish()
            return
        }


        setupRecyclerView()
    }


    private fun setupRecyclerView() {
        commentsAdapter = commentsRvAdapter(emptyList())!!
        rvComments.layoutManager = LinearLayoutManager(this)
        rvComments.adapter = commentsAdapter
    }


    override fun onResume() {
        super.onResume()
        if (postId != -1) {
            fetchPostDetails()
            fetchComments()
        }
    }


    private fun fetchPostDetails() {
        val apiClient = ApiClient.buildApiClient(ApiInterface::class.java)
        apiClient.getPostById(postId).enqueue(object : Callback<Post> {
            override fun onResponse(call: Call<Post>, response: Response<Post>) {
                if (!isFinishing && !isDestroyed) {
                    if (response.isSuccessful) {
                        response.body()?.let { post ->
                            tvPostTitle.text = post.title
                            tvPostBody.text = post.body
                        } ?: run {
                            Toast.makeText(this@ViewPostActivity, "Post details are empty.", Toast.LENGTH_SHORT).show()
                            Log.w(TAG, "fetchPostDetails: Response successful but body is null for postId: $postId")
                        }
                    } else {
                        val errorMsg = "Failed to load post details. Code: ${response.code()}"
                        Toast.makeText(this@ViewPostActivity, errorMsg, Toast.LENGTH_SHORT).show()
                        Log.e(TAG, "fetchPostDetails error for postId $postId: ${response.code()} - ${response.message()}")
                        try { Log.e(TAG, "Error body: ${response.errorBody()?.string()}") }
                        catch (e: Exception) { Log.e(TAG, "Error reading error body for post details", e) }
                    }
                }
            }


            override fun onFailure(call: Call<Post>, t: Throwable) {
                if (!isFinishing && !isDestroyed) {
                    Toast.makeText(this@viewPostActivity, "Error fetching post: ${t.message}", Toast.LENGTH_LONG).show()
                    Log.e(TAG, "fetchPostDetails failure for postId $postId", t)
                }
            }
        })
    }


    private fun fetchComments() {
        val apiClient = ApiClient.buildApiClient(ApiInterface::class.java)
        apiClient.getCommentsByPostId(postId).enqueue(object : Callback<List<Comment>> {
            override fun onResponse(call: Call<List<Comment>>, response: Response<List<Comment>>) {
                if (!isFinishing && !isDestroyed) {
                    if (response.isSuccessful) {
                        val comments = response.body()
                        if (comments != null) {
                            if (::commentsAdapter.isInitialized) {
                                commentsAdapter.updateComments(comments)
                            }
                        } else {
                            if (::commentsAdapter.isInitialized) {
                                commentsAdapter.updateComments(emptyList())
                            }
                            Toast.makeText(this@ViewPostActivity, "No comments found.", Toast.LENGTH_SHORT).show()
                            Log.w(TAG, "fetchComments: Response successful but body is null (no comments) for postId: $postId")
                        }
                    } else {
                        val errorMsg = "Failed to load comments. Code: ${response.code()}"
                        Toast.makeText(this@ViewPostActivity, errorMsg, Toast.LENGTH_SHORT).show()
                        Log.e(TAG, "fetchComments error for postId $postId: ${response.code()} - ${response.message()}")
                        try { Log.e(TAG, "Error body: ${response.errorBody()?.string()}") }
                        catch (e: Exception) { Log.e(TAG, "Error reading error body for comments", e) }
                    }
                }
            }


            override fun onFailure(call: Call<List<Comment>>, t: Throwable) {
                if (!isFinishing && !isDestroyed) {
                    Toast.makeText(this@ViewPostActivity, "Error fetching comments: ${t.message}", Toast.LENGTH_LONG).show()
                    Log.e(TAG, "fetchComments failure for postId $postId", t)
                }
            }
        })
    }
}


