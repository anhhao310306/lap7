package com.example.coursemanagement.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

// Import data class từ package model
import com.example.coursemanagement.model.Course

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseAppScreen() {
    val db = Firebase.firestore
    val context = LocalContext.current

    var courseId by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }

    var courseList by remember { mutableStateOf(listOf<Course>()) }

    LaunchedEffect(Unit) {
        db.collection("Courses").addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            if (snapshot != null) {
                val courses = snapshot.documents.mapNotNull { doc ->
                    val course = doc.toObject(Course::class.java)
                    course?.id = doc.id
                    course
                }
                courseList = courses
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("GFG - Quản lý khóa học", color = Color.White) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F9D58))
        )

        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = courseName,
                onValueChange = { courseName = it },
                label = { Text("Tên khóa học") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = courseDuration,
                onValueChange = { courseDuration = it },
                label = { Text("Thời gian") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = courseDescription,
                onValueChange = { courseDescription = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(
                    onClick = {
                        val newCourse = Course("", courseName, courseDuration, courseDescription)
                        db.collection("Courses").add(newCourse)
                            .addOnSuccessListener { Toast.makeText(context, "Thêm thành công", Toast.LENGTH_SHORT).show() }
                        courseName = ""; courseDuration = ""; courseDescription = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
                ) { Text("Add Data") }

                Button(
                    onClick = {
                        if (courseId.isNotEmpty()) {
                            val updatedCourse = mapOf(
                                "courseName" to courseName,
                                "courseDuration" to courseDuration,
                                "courseDescription" to courseDescription
                            )
                            db.collection("Courses").document(courseId).update(updatedCourse)
                                .addOnSuccessListener { Toast.makeText(context, "Sửa thành công", Toast.LENGTH_SHORT).show() }
                            courseId = ""; courseName = ""; courseDuration = ""; courseDescription = ""
                        } else {
                            Toast.makeText(context, "Hãy chọn 1 khóa học để sửa", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
                ) { Text("Update Data") }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(courseList) { course ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            courseId = course.id
                            courseName = course.courseName
                            courseDuration = course.courseDuration
                            courseDescription = course.courseDescription
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = course.courseName, color = Color(0xFF0F9D58), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = course.courseDuration, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = course.courseDescription, fontSize = 14.sp)
                        }

                        IconButton(onClick = {
                            db.collection("Courses").document(course.id).delete()
                                .addOnSuccessListener { Toast.makeText(context, "Đã xóa", Toast.LENGTH_SHORT).show() }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}