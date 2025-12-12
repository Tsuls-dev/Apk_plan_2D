package com.example.planactivity.adapter;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.planactivity.Element;
import com.example.planactivity.Element2;
import com.example.planactivity.R;

import java.util.List;

public class PlanElementAdapter extends RecyclerView.Adapter<PlanElementAdapter.PlanViewHolder> {

    private final List<Element> planElements;

    // Constructeur : reçoit la liste des éléments de plan à afficher
    public PlanElementAdapter(List<Element> planElements) {
        this.planElements = planElements;
    }

    // Crée de nouvelles vues (appelé par le layout manager)
    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_plan, parent, false);
        return new PlanViewHolder(view);
    }

    // Remplace le contenu d'une vue (appelé par le layout manager)
    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        Element currentElement = planElements.get(position);

        // Affiche les données de l'objet Element2 dans les TextViews
        holder.tvPlanName.setText(currentElement.getNom());
        holder.tvPlanType.setText("Type: " + currentElement.getType());

        // Gère le clic sur l'élément (ex: pour l'ouvrir dans DessinPlanActivity)
        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Clic sur : " + currentElement.getNom(), Toast.LENGTH_SHORT).show();
            // 💡 Logique pour ouvrir le plan : Vous enverriez l'ID du plan ou le nom du fichier
            // à DessinPlanActivity via un Intent ici.
        });
    }

    // Retourne la taille de votre dataset (appelé par le layout manager)
    @Override
    public int getItemCount() {
        return planElements.size();
    }

    // Classe interne ViewHolder : fournit une référence aux vues pour chaque élément de la liste
    public static class PlanViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvPlanName;
        public final TextView tvPlanType;

        public PlanViewHolder(View view) {
            super(view);
            tvPlanName = view.findViewById(R.id.tv_plan_name);
            tvPlanType = view.findViewById(R.id.tv_plan_type);
        }
    }
}
