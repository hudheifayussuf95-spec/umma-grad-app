package com.frostdev.kutako;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GraduantAdapter extends RecyclerView.Adapter<GraduantAdapter.ViewHolder> {

    private List<Graduant> graduantList;

    public GraduantAdapter(List<Graduant> graduantList) {
        this.graduantList = graduantList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView textName, textRegNo, textProgram, textClass;

        public ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textRegNo = itemView.findViewById(R.id.textRegNo);
            textProgram = itemView.findViewById(R.id.textProgram);
            textClass = itemView.findViewById(R.id.textClass);
        }
    }

    @NonNull
    @Override
    public GraduantAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_graduant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GraduantAdapter.ViewHolder holder, int position) {
        Graduant graduant = graduantList.get(position);
        holder.textName.setText(graduant.name);
        holder.textRegNo.setText("Reg No: " + graduant.regNo);
        holder.textProgram.setText("Program: " + graduant.program);
        holder.textClass.setText("Class: " + graduant.className);
    }

    @Override
    public int getItemCount() {
        return graduantList.size();
    }
}
