package com.energywatch.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.energywatch.R
import com.energywatch.data.model.EnergySource
import com.energywatch.util.EnergyConverter
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
    private lateinit var viewModel: DashboardViewModel

    private lateinit var batteryProgressBar: ProgressBar
    private lateinit var batteryPercentText: TextView
    private lateinit var solarValueText: TextView
    private lateinit var kineticValueText: TextView
    private lateinit var thermalValueText: TextView
    private lateinit var activeSourceText: TextView
    private lateinit var totalHarvestedText: TextView
    private lateinit var activeSourceIcon: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(DashboardViewModel::class.java)

        // Initialize views
        batteryProgressBar = view.findViewById(R.id.batteryProgressBar)
        batteryPercentText = view.findViewById(R.id.batteryPercentText)
        solarValueText = view.findViewById(R.id.solarValueText)
        kineticValueText = view.findViewById(R.id.kineticValueText)
        thermalValueText = view.findViewById(R.id.thermalValueText)
        activeSourceText = view.findViewById(R.id.activeSourceText)
        totalHarvestedText = view.findViewById(R.id.totalHarvestedText)
        activeSourceIcon = view.findViewById(R.id.activeSourceIcon)

        // Observe energy data changes
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.energyData.collect { data ->
                data?.let {
                    updateUI(it)
                }
            }
        }

        // Observe total harvested energy
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalHarvestedEnergy.collect { energy ->
                totalHarvestedText.text = "${EnergyConverter.formatEnergy(energy)} total"
            }
        }
    }

    private fun updateUI(data: com.energywatch.data.model.EnergyData) {
        // Update battery info
        batteryProgressBar.progress = data.batteryLevel
        batteryPercentText.text = "${data.batteryLevel}%"

        // Update energy source values
        solarValueText.text = EnergyConverter.formatEnergy(data.solarEnergy)
        kineticValueText.text = EnergyConverter.formatEnergy(data.kineticEnergy)
        thermalValueText.text = EnergyConverter.formatEnergy(data.thermalEnergy)

        // Update active source information
        val sourceText = when (data.activeSource) {
            EnergySource.SOLAR -> "Solar"
            EnergySource.KINETIC -> "Kinetic"
            EnergySource.THERMAL -> "Thermal"
            else -> "None"
        }
        activeSourceText.text = "$sourceText active"

        // Update source icon
        val iconResId = when (data.activeSource) {
            EnergySource.SOLAR -> R.drawable.ic_solar
            EnergySource.KINETIC -> R.drawable.ic_kinetic
            EnergySource.THERMAL -> R.drawable.ic_thermal
            else -> R.drawable.ic_battery
        }
        activeSourceIcon.setImageResource(iconResId)
    }
}
