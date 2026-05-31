package com.Aliesa.electricitybill;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ElectricityBillDao {

    @Insert
    void insert(ElectricityBill bill);

    @Update
    void update(ElectricityBill bill);

    @Delete
    void delete(ElectricityBill bill);

    @Query("SELECT * FROM electricity_bills ORDER BY id DESC")
    List<ElectricityBill> getAllBills();

    @Query("SELECT * FROM electricity_bills WHERE id = :id LIMIT 1")
    ElectricityBill getBillById(int id);
}