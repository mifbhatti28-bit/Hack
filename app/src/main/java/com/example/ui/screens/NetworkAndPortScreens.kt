package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PortLabData
import com.example.data.SecurityToolsEngine
import com.example.data.SimulatedHostScan
import com.example.data.SubnetCalculation
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors
import kotlin.math.roundToInt

private val osiLayers = listOf(
    "7. Application" to "HTTPS, DNS, SSH, SMTP — App data & APIs; enforce auth, input validation, TLS.",
    "6. Presentation" to "TLS encryption, X.509 encoding, compression & serialization.",
    "5. Session" to "Session lifecycle, tokens, and connection state coordination.",
    "4. Transport" to "TCP/UDP ports, flow control, firewall stateful port filtering.",
    "3. Network" to "IPv4/IPv6 addressing, routing, ACLs, and subnet segmentation.",
    "2. Data Link" to "Ethernet MAC frames, VLAN 802.1Q isolation, ARP spoofing protection.",
    "1. Physical" to "Fiber optics, Cat6 cabling, Wi-Fi RF spectrum."
)

private val topologyNodes = listOf(
    "Firewall" to "Inspects ingress/egress traffic by IP, port, and state. Blocks unauthorized lateral paths.",
    "Router" to "Routes IP packets between WAN and segmented internal subnets using routing tables.",
    "Switch" to "Forwards Ethernet frames on LAN using MAC tables and isolates VLANs.",
    "DMZ Web Server" to "Public-facing reverse proxy placed in a restricted DMZ subnet with no direct DB internet access.",
    "DNS Server" to "Resolves domain names; enforces DNSSEC and query logging to spot C2 domains.",
    "Workstation" to "Endpoint client protected by EDR, host firewall, and least-privilege user accounts."
)

@Composable
fun NetworkSecurityCenterScreen() {
    val cyber = LocalCyberColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Topology/OSI, 1=Subnet Calc, 2=Firewalls & IPv4/v6
    var selectedOsi by remember { mutableIntStateOf(0) }
    var selectedNode by remember { mutableStateOf(topologyNodes.first()) }
    var ipInput by remember { mutableStateOf("192.168.10.25") }
    var cidr by remember { mutableIntStateOf(24) }
    var subnetResult by remember { mutableStateOf<SubnetCalculation?>(SecurityToolsEngine.calculateSubnet("192.168.10.25", 24)) }
    var subnetError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("OSI & Topology") }, modifier = Modifier.weight(1f))
                FilterChip(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text("Subnet Calc") }, modifier = Modifier.weight(1f))
                FilterChip(selected = selectedTab == 2, onClick = { selectedTab = 2 }, label = { Text("TCP/IP & FW") }, modifier = Modifier.weight(1f))
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Hub, contentDescription = null, tint = cyber.accentGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Interactive Network Topology (Segmented Lab)", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(10.dp))
                        // Visual topology links diagram
                        val accentG = cyber.accentGreen
                        val accentB = cyber.accentBlue
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        ) {
                            val yMid = size.height / 2f
                            val xs = listOf(0.1f, 0.3f, 0.5f, 0.7f, 0.9f).map { size.width * it }
                            for (i in 0 until xs.size - 1) {
                                drawLine(
                                    color = accentB,
                                    start = Offset(xs[i], yMid),
                                    end = Offset(xs[i + 1], yMid),
                                    strokeWidth = 4f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f))
                                )
                            }
                            xs.forEachIndexed { idx, x ->
                                drawCircle(
                                    color = if (idx == 1) accentG else accentB,
                                    radius = 22f,
                                    center = Offset(x, yMid)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Router", "Firewall", "Switch", "DMZ", "Client").forEach { lbl ->
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = cyber.accentBlue)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            topologyNodes.take(3).forEach { node ->
                                FilterChip(
                                    selected = selectedNode.first == node.first,
                                    onClick = { selectedNode = node },
                                    label = { Text(node.first) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            topologyNodes.drop(3).forEach { node ->
                                FilterChip(
                                    selected = selectedNode.first == node.first,
                                    onClick = { selectedNode = node },
                                    label = { Text(node.first.substringBefore(" ")) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(selectedNode.first, style = MaterialTheme.typography.titleSmall, color = cyber.accentGreen)
                                Text(selectedNode.second, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("OSI 7-Layer Interactive Explorer", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        osiLayers.forEachIndexed { idx, (name, detail) ->
                            val selected = selectedOsi == idx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) cyber.accentGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { selectedOsi = idx }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall, color = if (selected) cyber.accentGreen else MaterialTheme.colorScheme.onSurface)
                                    if (selected) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(detail, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("IPv4 Subnet Calculator", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = ipInput,
                            onValueChange = { ipInput = it },
                            label = { Text("IPv4 Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("CIDR Prefix: /$cidr", style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue)
                        Slider(
                            value = cidr.toFloat(),
                            onValueChange = { cidr = it.roundToInt() },
                            valueRange = 8f..32f
                        )
                        Button(
                            onClick = {
                                try {
                                    subnetResult = SecurityToolsEngine.calculateSubnet(ipInput, cidr)
                                    subnetError = null
                                } catch (e: Exception) {
                                    subnetError = e.localizedMessage
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Calculate Subnet")
                        }

                        if (subnetError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(subnetError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }

                        subnetResult?.let { sub ->
                            Spacer(Modifier.height(12.dp))
                            Surface(shape = RoundedCornerShape(12.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    """
                                    Scope:      ${sub.ipClassAndScope}
                                    Network:    ${sub.networkAddress}/${sub.cidr}
                                    Mask:       ${sub.subnetMask}
                                    Wildcard:   ${sub.wildcardMask}
                                    Broadcast:  ${sub.broadcastAddress}
                                    Usable:     ${sub.firstUsable} - ${sub.lastUsable}
                                    Host Count: ${sub.usableHosts}
                                    """.trimIndent(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cyber.terminalText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("TCP/IP, Private vs Public IPs & Firewalls", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "• Private IPv4 (RFC 1918): 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16 — routed internally behind NAT.\n" +
                                "• IPv6: 128-bit address space eliminating NAT exhaustion; Unique Local (fc00::/7) vs Global (2000::/3).\n" +
                                "• Stateful Firewalls track active TCP/UDP sessions and apply Default-Deny inbound policies.\n" +
                                "• Network Segmentation places public proxies in a DMZ while keeping databases in private subnets.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun PortServiceLabScreen(
    onLogHistory: (tool: String, target: String, summary: String, severity: String, simulated: Boolean) -> Unit
) {
    val cyber = LocalCyberColors.current
    var selectedHost by remember { mutableStateOf<SimulatedHostScan?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = cyber.medium.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lan, contentDescription = null, tint = cyber.accentGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Simulated Port Lab", style = MaterialTheme.typography.titleMedium)
                    }
                    ClassificationBadge("SIMULATED")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Select a predefined training host below to practice interpreting open ports and recommending defensive hardening. Unrestricted scanning of external systems is disabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PortLabData.simulatedHosts.forEach { host ->
                        FilterChip(
                            selected = selectedHost?.hostLabel == host.hostLabel,
                            onClick = {
                                selectedHost = host
                                onLogHistory("Port Lab", host.hostLabel, host.summary, "Informational", true)
                            },
                            label = { Text(host.hostLabel.substringBefore(".")) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                selectedHost?.let { host ->
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("[SIMULATED RESULT] ${host.environment}", style = MaterialTheme.typography.labelSmall, color = cyber.medium)
                            host.openPorts.forEach { (port, note) ->
                                Text("• $port -> $note", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall, color = cyber.terminalText)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(host.summary, style = MaterialTheme.typography.bodySmall, color = cyber.accentBlue)
                        }
                    }
                }
            }
        }

        item { Text("Common Ports & Defensive Guide", style = MaterialTheme.typography.titleMedium) }

        items(PortLabData.ports) { p ->
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Port ${p.port} • ${p.service}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cyber.accentGreen)
                    Surface(shape = RoundedCornerShape(6.dp), color = cyber.accentBlue.copy(alpha = 0.16f)) {
                        Text(p.protocol, style = MaterialTheme.typography.labelSmall, color = cyber.accentBlue, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(p.purpose, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text("Risks: ${p.risks}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(4.dp))
                Text("Defense: ${p.defensiveRecommendations}", style = MaterialTheme.typography.bodySmall, color = cyber.accentGreen)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
