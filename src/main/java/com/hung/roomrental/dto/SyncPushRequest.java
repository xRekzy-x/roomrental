package com.hung.roomrental.dto;

import com.hung.roomrental.entity.Payment;
import com.hung.roomrental.entity.Renter;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.entity.UtilityBill;
import com.hung.roomrental.entity.Vehicle;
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
    private List<Room> rooms = new ArrayList<>();
    private List<Renter> renters = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<UtilityBill> utilityBills = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();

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