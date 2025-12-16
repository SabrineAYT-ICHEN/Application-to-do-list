package com.estn.todolist;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.estn.todolist.adapters.TaskAdapter;
import com.estn.todolist.models.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText taskEditText;
    private Button addTaskButton;
    private Button logoutButton;
    private RecyclerView tasksRecyclerView;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation de Firestore et Firebase Auth
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Récupération de l'ID de l'utilisateur connecté
        if (mAuth.getCurrentUser() != null) {
            currentUserId = mAuth.getCurrentUser().getUid();
        }
        else {
            // Si pas d'utilisateur connecté, retour au login
            navigateToLogin();
            return;
        }

        // Récupération des vues
        taskEditText = findViewById(R.id.taskEditText);
        addTaskButton = findViewById(R.id.addTaskButton);
        logoutButton = findViewById(R.id.logoutButton);
        tasksRecyclerView = findViewById(R.id.tasksRecyclerView);

        // Configuration du RecyclerView
        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList, this::updateTaskStatus, this::deleteTask);
        tasksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tasksRecyclerView.setAdapter(taskAdapter);

        // Bouton pour ajouter une tâche
        addTaskButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTask();
            }
        });

        // Bouton de déconnexion
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                navigateToLogin();
            }
        });

        // Écoute en temps réel des tâches de l'utilisateur
        loadTasksRealTime();
    }

    // Méthode pour ajouter une nouvelle tâche
    private void addTask() {
        String taskTitle = taskEditText.getText().toString().trim();

        if (TextUtils.isEmpty(taskTitle)) {
            taskEditText.setError("Veuillez saisir une tâche");
            return;
        }

        // Création d'un Map pour les données de la tâche
        Map<String, Object> task = new HashMap<>();
        task.put("title", taskTitle);
        task.put("isCompleted", false);
        task.put("userId", currentUserId);

        // Ajout du document dans la collection "tasks"
        db.collection("tasks")
                .add(task)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(MainActivity.this,
                            "Tâche ajoutée avec succès", Toast.LENGTH_SHORT).show();
                    taskEditText.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this,
                            "Erreur lors de l'ajout: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // Méthode pour charger les tâches en temps réel avec addSnapshotListener
    private void loadTasksRealTime() {
        db.collection("tasks")
                .whereEqualTo("userId", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(MainActivity.this,
                                "Erreur lors du chargement: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        taskList.clear();
                        for (QueryDocumentSnapshot document : value) {
                            Task task = document.toObject(Task.class);
                            task.setId(document.getId());
                            taskList.add(task);
                        }
                        taskAdapter.notifyDataSetChanged();
                    }
                });
    }

    // Méthode pour mettre à jour le statut d'une tâche (basculer entre complété/non complété)
    private void updateTaskStatus(Task task) {
        // Basculer le statut : si complété, mettre à non complété, et vice versa
        boolean newStatus = !(task.getIsCompleted() != null && task.getIsCompleted());
        
        db.collection("tasks")
                .document(task.getId())
                .update("isCompleted", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this,
                            "Tâche mise à jour", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this,
                            "Erreur lors de la mise à jour: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // Méthode pour supprimer une tâche
    private void deleteTask(Task task) {
        db.collection("tasks")
                .document(task.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this,
                            "Tâche supprimée", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this,
                            "Erreur lors de la suppression: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // Navigation vers LoginActivity
    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}