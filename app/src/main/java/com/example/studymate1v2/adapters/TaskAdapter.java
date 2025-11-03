package com.example.studymate1v2.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate1v2.R;
import com.example.studymate1v2.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    public interface Callback {
        void onDelete(Task task);
        void onToggleComplete(Task task);
    }

    private final List<Task> tasks;
    private final boolean isGroupLeader;
    private final Callback callback;

    public TaskAdapter(List<Task> tasks, boolean isGroupLeader, Callback callback) {
        this.tasks = tasks;
        this.isGroupLeader = isGroupLeader;
        this.callback = callback;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.task_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task t = tasks.get(position);
        holder.title.setText(t.getTitle());
        holder.description.setText(t.getDescription());

        // show/hide description based on expanded state
        holder.description.setVisibility(t.isExpanded() ? View.VISIBLE : View.GONE);

        // style for completed
        if (t.isCompleted()) {
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setTextColor(0xFF888888); // gray
        } else {
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.title.setTextColor(0xFF000000); // black
        }

        // group leader buttons
        if (isGroupLeader) {
            holder.buttonsContainer.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (callback != null) callback.onDelete(t);
            });
            holder.btnComplete.setOnClickListener(v -> {
                t.setCompleted(!t.isCompleted());
                if (callback != null) callback.onToggleComplete(t);
                notifyItemChanged(position);
            });
        } else {
            holder.buttonsContainer.setVisibility(View.GONE);
        }

        // clicking on item toggles expanded
        holder.itemView.setOnClickListener(v -> {
            t.setExpanded(!t.isExpanded());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, description;
        View buttonsContainer;
        Button btnDelete, btnComplete;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textTitle);
            description = itemView.findViewById(R.id.textDescription);
            buttonsContainer = itemView.findViewById(R.id.buttonsContainer);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}