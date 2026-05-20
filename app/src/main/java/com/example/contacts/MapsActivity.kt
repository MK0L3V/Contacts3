package com.example.contacts

import android.location.Geocoder
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.example.contacts.databinding.ActivityMapsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Address
import java.util.Locale
import com.google.android.gms.location.LocationServices

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var binding: ActivityMapsBinding

    private lateinit var address: String
    private lateinit var name: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        address = intent.getStringExtra("CONTACT_ADDRESS") as String
        name = intent.getStringExtra("CONTACT_NAME") as String



        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        mMap.isMyLocationEnabled = true

        findAndMarkLocation()
    }

    private fun findAndMarkLocation(){
        lifecycleScope.launch {
            val geocoder = Geocoder(this@MapsActivity, Locale.getDefault())
            try {
                val addresses = withContext(Dispatchers.IO){
                    geocoder.getFromLocationName(address, 1)
                }
                if(addresses != null && addresses.isNotEmpty()){
                    val address = addresses[0]
                    val latLng = LatLng(address.latitude, address.longitude)


                    mMap.addMarker(MarkerOptions().position(latLng).title(name))
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))


                }else{
                    Toast.makeText(this@MapsActivity,
                        "Location not found", Toast.LENGTH_SHORT).show()
                }

            }catch (e: Exception){
                Toast.makeText(this@MapsActivity,
                    "Error: ${e.message}", Toast.LENGTH_SHORT).show()

            }

        }

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                mMap.isMyLocationEnabled = true
                findAndMarkLocation()
            }
        }
    }
}