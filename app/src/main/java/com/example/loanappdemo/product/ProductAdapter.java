package com.example.loanappdemo.product;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.loanappdemo.R;
import com.example.loanappdemo.model.LoanProduct;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<LoanProduct> productList = new ArrayList<>();

    public ProductAdapter(Context context, List<LoanProduct> initialList) {
        this.inflater = LayoutInflater.from(context);
        if (initialList != null) {
            this.productList.addAll(initialList);
        }
    }

    public void updateData(List<LoanProduct> newList) {
        productList.clear();
        if (newList != null) {
            productList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return productList.size();
    }

    @Override
    public LoanProduct getItem(int position) {
        return productList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_loan_product, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.item_lp_name);
            holder.tvAmount = convertView.findViewById(R.id.item_lp_amount);
            holder.tvRate = convertView.findViewById(R.id.item_lp_rate);
            holder.tvTerm = convertView.findViewById(R.id.item_lp_term);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        LoanProduct product = getItem(position);
        String name = product.getProductName() != null ? product.getProductName() : "未命名产品";
        holder.tvName.setText(name);
        holder.tvAmount.setText(String.format(Locale.CHINA, "额度：%.2f - %.2f 元", product.getMinAmount(), product.getMaxAmount()));
        holder.tvRate.setText(String.format(Locale.CHINA, "参考利率：%.2f%%", product.getInterestRate() * 100));
        holder.tvTerm.setText(String.format(Locale.CHINA, "最长期限：%d 个月", product.getTerm()));

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvAmount;
        TextView tvRate;
        TextView tvTerm;
    }
}
