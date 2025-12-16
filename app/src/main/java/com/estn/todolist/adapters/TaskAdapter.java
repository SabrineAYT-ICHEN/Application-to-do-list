package com.estn.todolist.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.estn.todolist.R;
import com.estn.todolist.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener onTaskClickListener;
    private OnTaskDeleteListener onTaskDeleteListener;

    // Interfaces pour gérer les clics
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskDeleteListener {
        void onTaskDelete(Task task);
    }

    public TaskAdapter(List<Task> taskList,
                       OnTaskClickListener onTaskClickListener,
                       OnTaskDeleteListener onTaskDeleteListener) {
        this.taskList = taskList;
        this.onTaskClickListener = onTaskClickListener;
        this.onTaskDeleteListener = onTaskDeleteListener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private TextView taskTitleTextView;
        private CheckBox taskCheckBox;
        private ImageButton deleteButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitleTextView = itemView.findViewById(R.id.taskTitleTextView);
            taskCheckBox = itemView.findViewById(R.id.taskCheckBox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(Task task) {
            taskTitleTextView.setText(task.getTitle());
            taskCheckBox.setChecked(task.getIsCompleted() != null && task.getIsCompleted());

            // Appliquer un style barré et changer la couleur si la tâche est terminée
            if (task.getIsCompleted() != null && task.getIsCompleted()) {
                taskTitleTextView.setPaintFlags(
                        taskTitleTextView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                );
                taskTitleTextView.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.text_secondary)
                );
                itemView.setAlpha(0.7f);
            } else {
                taskTitleTextView.setPaintFlags(
                        taskTitleTextView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG)
                );
                taskTitleTextView.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.text_primary)
                );
                itemView.setAlpha(1.0f);
            }

            // Gestion du clic sur la checkbox
            taskCheckBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onTaskClickListener.onTaskClick(task);
                }
            });

            // Gestion du clic sur le bouton de suppression
            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onTaskDeleteListener.onTaskDelete(task);
                }
            });
        }
    }
}
