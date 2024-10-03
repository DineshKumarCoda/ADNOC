package com.fertail.istock.database

import androidx.room.TypeConverter
import com.fertail.istock.model.AssetBuilding
import com.fertail.istock.model.AssetCondition
import com.fertail.istock.model.AssetImages
import com.fertail.istock.model.AttributesItem
import com.fertail.istock.model.BOMModel
import com.fertail.istock.model.Catalogue
import com.fertail.istock.model.DataObservations
import com.fertail.istock.model.EquipmentItem
import com.fertail.istock.model.GIS
import com.fertail.istock.model.Observations
import com.fertail.istock.model.PVuser
import com.fertail.istock.model.Vendorsuppliers
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromVendorsuppliersList(value: List<Vendorsuppliers>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toVendorsuppliersList(value: String?): List<Vendorsuppliers>? {
        val listType = object : TypeToken<List<Vendorsuppliers>>() {}.type
        return gson.fromJson(value, listType)
    }


    @TypeConverter
    fun fromObservationsList(value: ArrayList<Observations>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toObservationsList(value: String?): ArrayList<Observations>? {
        val listType = object : TypeToken<ArrayList<Observations>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromPVuser(value: PVuser?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toPVuser(value: String?): PVuser? {
        return gson.fromJson(value, PVuser::class.java)
    }

    @TypeConverter
    fun fromGIS(value: GIS?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toGIS(value: String?): GIS? {
        return gson.fromJson(value, GIS::class.java)
    }

    @TypeConverter
    fun fromAssetCondition(value: AssetCondition?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAssetCondition(value: String?): AssetCondition? {
        return gson.fromJson(value, AssetCondition::class.java)
    }

    @TypeConverter
    fun fromAssetImages(value: AssetImages?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAssetImages(value: String?): AssetImages? {
        return gson.fromJson(value, AssetImages::class.java)
    }


    @TypeConverter
    fun fromCatalogue(value: Catalogue?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toCatalogue(value: String?): Catalogue? {
        return gson.fromJson(value, Catalogue::class.java)
    }

    @TypeConverter
    fun fromAssetBuilding(value: AssetBuilding?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAssetBuilding(value: String?): AssetBuilding? {
        return gson.fromJson(value, AssetBuilding::class.java)
    }

    @TypeConverter
    fun fromBOMModelList(value: ArrayList<BOMModel>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBOMModelList(value: String?): ArrayList<BOMModel>? {
        return gson.fromJson(value, object : TypeToken<ArrayList<BOMModel>>() {}.type)
    }

    @TypeConverter
    fun fromAttributesItemList(value: ArrayList<AttributesItem>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAttributesItemList(value: String?): ArrayList<AttributesItem>? {
        return gson.fromJson(value, object : TypeToken<ArrayList<AttributesItem>>() {}.type)
    }


    @TypeConverter
    fun fromDataObservationsList(dataObservations: ArrayList<DataObservations>?): String? {
        return Gson().toJson(dataObservations)
    }

    @TypeConverter
    fun toDataObservationsList(dataObservationsString: String?): ArrayList<DataObservations>? {
        val type = object : TypeToken<ArrayList<DataObservations>>() {}.type
        return Gson().fromJson(dataObservationsString, type)
    }


    @TypeConverter
    fun fromEquipmentItem(equipmentItem: EquipmentItem?): String? {
        return Gson().toJson(equipmentItem)
    }

    @TypeConverter
    fun toEquipmentItem(equipmentItemString: String?): EquipmentItem? {
        return Gson().fromJson(equipmentItemString, EquipmentItem::class.java)
    }

}
