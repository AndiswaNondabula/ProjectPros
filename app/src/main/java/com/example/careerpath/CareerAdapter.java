package com.example.careerpath;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerpath.Career;

import java.util.List;

public class CareerAdapter extends RecyclerView.Adapter<CareerAdapter.ViewHolder> {

    private List<Career> careers;
    private OnCareerClickListener listener;

    public interface OnCareerClickListener {
        void onCareerSelected(int careerID, boolean isSelected);
    }

    public CareerAdapter(List<Career> careers, OnCareerClickListener listener) {
        this.careers = careers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_career, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Career career = careers.get(position);

        // Set career title
        holder.tvCareerTitle.setText(career.getTitle());

        // Set checkbox state WITHOUT triggering listener
        holder.cbCareer.setOnCheckedChangeListener(null); // Remove previous listener
        holder.cbCareer.setChecked(career.isSelected());

        // Set new checked change listener
        holder.cbCareer.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    Career currentCareer = careers.get(currentPosition);
                    currentCareer.setSelected(isChecked);
                    listener.onCareerSelected(currentCareer.getCareerID(), isChecked);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return careers != null ? careers.size() : 0;
    }

    public void updateCareerSelection(int careerID, boolean isSelected) {
        for (int i = 0; i < careers.size(); i++) {
            Career career = careers.get(i);
            if (career.getCareerID() == careerID) {
                career.setSelected(isSelected);
                notifyItemChanged(i);
                break;
            }
        }
    }

    public void updateAllCareers(List<Career> newCareers) {
        this.careers = newCareers;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbCareer;
        TextView tvCareerTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbCareer = itemView.findViewById(R.id.cbCareer);
            tvCareerTitle = itemView.findViewById(R.id.tvCareerTitle);
        }
    }
}