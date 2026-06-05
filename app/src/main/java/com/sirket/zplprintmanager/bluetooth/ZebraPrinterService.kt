package com.sirket.zplprintmanager.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class ZebraPrinterService {
    private var bluetoothSocket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null
    private val TAG = "ZebraPrinterService"

    // Standard UUID for serial port profile
    private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    @SuppressLint("MissingPermission")
    suspend fun connectPrinter(macAddress: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Önceki bağlantıyı kapat
            disconnectPrinter()
            
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            val device = bluetoothAdapter.getRemoteDevice(macAddress)
            
            Log.d(TAG, "Yazıcıya bağlanılıyor: $macAddress")
            
            bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            
            // Bağlantı kurulmadan önce biraz bekle
            delay(500)
            
            bluetoothSocket?.connect()
            
            // Bağlantı kuruluğundan sonra biraz daha bekle
            delay(500)
            
            inputStream = bluetoothSocket?.inputStream
            outputStream = bluetoothSocket?.outputStream
            
            Log.d(TAG, "Yazıcıya başarıyla bağlandı: $macAddress")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Bağlantı hatası: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun printZpl(zplCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (bluetoothSocket == null || !bluetoothSocket!!.isConnected) {
                return@withContext Result.failure(Exception("Yazıcı bağlı değil"))
            }
            
            if (outputStream == null) {
                return@withContext Result.failure(Exception("Output stream null"))
            }
            
            Log.d(TAG, "ZPL kodu gönderiliyor: ${zplCode.length} byte")
            
            // ZPL kodunu byte array'e çevir
            val zplBytes = zplCode.toByteArray(Charsets.UTF_8)
            
            // Veriyi gönder
            outputStream?.write(zplBytes)
            outputStream?.flush()
            
            // Yazdırma işleminin tamamlanması için bekle
            delay(2000)
            
            Log.d(TAG, "ZPL kodu başarıyla gönderildi")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Yazdırma hatası: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun disconnectPrinter(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Eğer bağlı değilse direkt return et
            if (bluetoothSocket == null) {
                return@withContext Result.success(Unit)
            }
            
            Log.d(TAG, "Yazıcı bağlantısı kapatılıyor")
            
            try {
                inputStream?.close()
            } catch (e: Exception) {
                Log.w(TAG, "Input stream kapatılırken hata: ${e.message}")
            }
            
            try {
                outputStream?.close()
            } catch (e: Exception) {
                Log.w(TAG, "Output stream kapatılırken hata: ${e.message}")
            }
            
            try {
                bluetoothSocket?.close()
            } catch (e: Exception) {
                Log.w(TAG, "Socket kapatılırken hata: ${e.message}")
            }
            
            inputStream = null
            outputStream = null
            bluetoothSocket = null
            
            Log.d(TAG, "Yazıcı bağlantısı kapatıldı")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Bağlantı kapatma hatası: ${e.message}")
            Result.failure(e)
        }
    }

    fun isPrinterConnected(): Boolean = bluetoothSocket?.isConnected ?: false
}