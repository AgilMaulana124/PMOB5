package com.example.p5

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PostAdapter
    private val posts = mutableListOf<Post>()
    private val IMAGE_PICK_CODE = 1000
    private var currentImageUri: Uri? = null
    private var editIndex: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        adapter = PostAdapter(posts, ::editPost, ::deletePost)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddDialog()
        }
    }

    fun showAddDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val btnSelectImage = dialogView.findViewById<Button>(R.id.btnSelectImage)

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, IMAGE_PICK_CODE)
        }

        AlertDialog.Builder(this)
            .setTitle(if (editIndex == null) "Add Post" else "Edit Post")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val username = etUsername.text.toString()
                val caption = etCaption.text.toString()
                val imageUri = currentImageUri?.toString() ?: ""

                if (editIndex == null) {
                    posts.add(Post(username, caption, imageUri))
                } else {
                    posts[editIndex!!] = Post(username, caption, imageUri)
                    editIndex = null
                }
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun editPost(position: Int) {
        editIndex = position
        currentImageUri = Uri.parse(posts[position].imageUri)
        showAddDialog()
    }

    private fun deletePost(position: Int) {
        posts.removeAt(position)
        adapter.notifyItemRemoved(position)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
            currentImageUri = data?.data
        }
    }
}
