package com.grocery.util;

import com.grocery.model.Bill;
import com.grocery.model.CartItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/** Builds the printable receipt text and saves it in the "bills" folder (File Handling). */
public final class ReceiptWriter {
    private static final String LINE = "-".repeat(48);
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy  hh:mm a");

    private ReceiptWriter() { }

    public static String buildReceipt(Bill bill, String cashierName) {
        StringBuilder sb = new StringBuilder();
        sb.append("              FRESHMART GROCERY STORE\n");
        sb.append("        Gopalpura Mod, Tonk Road, Jaipur\n");
        sb.append("              GSTIN: 08ABCDE1234F1Z5\n");
        sb.append(LINE).append('\n');
        sb.append(String.format("Bill No : %-12d Date: %s%n", bill.getBillId(),
                                bill.getBillDate().format(FMT)));
        sb.append(String.format("Customer: %s (%s)%n", bill.getCustomerName(),
                                bill.getCustomerPhone()));
        sb.append(String.format("Cashier : %s%n", cashierName));
        sb.append(LINE).append('\n');
        sb.append(String.format("%-24s %3s %8s %9s%n", "Item", "Qty", "Rate", "Amount"));
        sb.append(LINE).append('\n');
        for (CartItem ci : bill.getItems()) {
            String name = ci.getProduct().getName();
            if (name.length() > 24) name = name.substring(0, 24);
            sb.append(String.format("%-24s %3d %8.2f %9.2f%n", name, ci.getQuantity(),
                                    ci.getProduct().getPrice(), ci.getAmount()));
        }
        sb.append(LINE).append('\n');
        sb.append(String.format("%37s %9.2f%n", "Sub Total :", bill.getSubtotal()));
        sb.append(String.format("%37s %9.2f%n", "GST :", bill.getGstAmount()));
        sb.append(String.format("%37s %9.2f%n",
                "Discount (" + (int) bill.getDiscountPercent() + "%) :", -bill.getDiscountAmount()));
        sb.append(LINE).append('\n');
        sb.append(String.format("%37s %9.2f%n", "GRAND TOTAL (Rs.) :", bill.getGrandTotal()));
        sb.append(LINE).append('\n');
        sb.append("        Thank you! Please visit again.\n");
        return sb.toString();
    }

    /** Saves the receipt as bills/Bill_<id>.txt and returns the file. */
    public static File save(Bill bill, String receiptText) throws IOException {
        File folder = new File("bills");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File file = new File(folder, "Bill_" + bill.getBillId() + ".txt");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(receiptText);
        }
        return file;
    }
}
