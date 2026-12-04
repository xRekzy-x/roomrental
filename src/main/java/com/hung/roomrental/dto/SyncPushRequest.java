package com.hung.roomrental.dto;

import com.hung.roomrental.entity.payment;
import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.utilityBill;
import com.hung.roomrental.entity.vehicle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncPushRequest {

    // Danh sách các bản ghi được thêm mới (CREATED) hoặc chỉnh sửa (UPDATED) dưới local
    private List<room> rooms = new ArrayList<>();
    private List<renter> renters = new ArrayList<>();
    private List<vehicle> vehicles = new ArrayList<>();
    private List<utilityBill> utilityBills = new ArrayList<>();
    private List<payment> payments = new ArrayList<>();

    // Danh sách ID của các bản ghi đã bị đánh dấu xóa (DELETED) dưới local
    private DeletedRecords deleted = new DeletedRecords();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeletedRecords {
        private List<String> roomNumbers = new ArrayList<>();
        private List<String> renterIds = new ArrayList<>();
        private List<String> vehicleIds = new ArrayList<>();
        private List<Long> utilityBillIds = new ArrayList<>();
        private List<Long> paymentIds = new ArrayList<>();
    }
}