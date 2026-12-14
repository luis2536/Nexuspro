package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusTextPrimary
import org.json.JSONArray
import org.json.JSONObject

private class CitySmart3DBridge(
    private val onSelectSector: (String) -> Unit
) {
    @JavascriptInterface
    fun selectSector(sectorId: String) {
        onSelectSector(sectorId)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CitySmart3DWebView(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSector: MunicipalSectorEntity?,
    truckPhase: Float,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }
    var controlsExpanded by remember { mutableStateOf(false) }
    var autoOrbit by remember { mutableStateOf(true) }

    val scenePayload = remember(sectors, workers, selectedSector?.id, truckPhase, autoOrbit) {
        val secArr = JSONArray().apply {
            sectors.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("zoneCode", s.zoneCode)
                    put("name", s.name)
                    put("lat", s.lat)
                    put("lng", s.lng)
                    put("selected", s.id == selectedSector?.id)
                    put("critical", s.openFaultsCount >= 3)
                    put("wastePct", s.wasteProgressPct)
                    put("works", s.activeWorksCount)
                    put("census", s.householdsCensused)
                    put("workers", s.activeWorkersNow)
                })
            }
        }
        val wrkArr = JSONArray().apply {
            workers.forEach { w ->
                put(JSONObject().apply {
                    put("name", w.fullName)
                    put("status", w.workStatus)
                    put("lat", w.lat)
                    put("lng", w.lng)
                })
            }
        }
        JSONObject().apply {
            put("sectors", secArr)
            put("workers", wrkArr)
            put("truckPhase", truckPhase.toDouble())
            put("autoOrbit", autoOrbit)
        }.toString()
    }

    LaunchedEffect(scenePayload, pageLoaded) {
        if (pageLoaded) {
            webViewRef?.evaluateJavascript("window.updateDigitalTwin && window.updateDigitalTwin($scenePayload);", null)
        }
    }

    val htmlScene = remember {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <script src="https://cdn.jsdelivr.net/npm/three@0.169.0/build/three.min.js"></script>
          <style>
            html, body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#070B14; touch-action:none; }
            canvas { display:block; width:100%; height:100%; }
          </style>
        </head>
        <body>
          <script>
          (function() {
            const scene = new THREE.Scene();
            scene.background = new THREE.Color(0x070B14);
            scene.fog = new THREE.FogExp2(0x070B14, 0.016);

            const camera = new THREE.PerspectiveCamera(44, window.innerWidth / Math.max(window.innerHeight, 1), 0.2, 220);
            const renderer = new THREE.WebGLRenderer({ antialias: true, powerPreference: 'high-performance' });
            renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
            renderer.setSize(window.innerWidth, window.innerHeight);
            renderer.toneMapping = THREE.ACESFilmicToneMapping;
            renderer.toneMappingExposure = 1.15;
            renderer.outputColorSpace = THREE.SRGBColorSpace;
            renderer.shadowMap.enabled = true;
            renderer.shadowMap.type = THREE.PCFSoftShadowMap;
            document.body.appendChild(renderer.domElement);

            // Procedural canvas textures (zero external texture URLs)
            function makeRoadTexture() {
              const c = document.createElement('canvas');
              c.width = 256; c.height = 256;
              const ctx = c.getContext('2d');
              ctx.fillStyle = '#0D1526';
              ctx.fillRect(0, 0, 256, 256);
              ctx.strokeStyle = 'rgba(14,165,233,0.18)';
              ctx.lineWidth = 2;
              for (let i = 0; i <= 256; i += 32) {
                ctx.beginPath(); ctx.moveTo(i, 0); ctx.lineTo(i, 256); ctx.stroke();
                ctx.beginPath(); ctx.moveTo(0, i); ctx.lineTo(256, i); ctx.stroke();
              }
              ctx.strokeStyle = 'rgba(16,185,129,0.22)';
              ctx.setLineDash([8, 8]);
              ctx.beginPath(); ctx.moveTo(128, 0); ctx.lineTo(128, 256); ctx.stroke();
              ctx.beginPath(); ctx.moveTo(0, 128); ctx.lineTo(256, 128); ctx.stroke();
              const tex = new THREE.CanvasTexture(c);
              tex.wrapS = THREE.RepeatWrapping;
              tex.wrapT = THREE.RepeatWrapping;
              tex.repeat.set(8, 8);
              tex.colorSpace = THREE.SRGBColorSpace;
              return tex;
            }

            function makeFacadeTexture(accentHex) {
              const c = document.createElement('canvas');
              c.width = 128; c.height = 256;
              const ctx = c.getContext('2d');
              ctx.fillStyle = '#111C33';
              ctx.fillRect(0, 0, 128, 256);
              for (let y = 10; y < 246; y += 16) {
                for (let x = 10; x < 118; x += 20) {
                  ctx.fillStyle = Math.random() > 0.25 ? accentHex : '#1E293B';
                  ctx.globalAlpha = Math.random() * 0.55 + 0.35;
                  ctx.fillRect(x, y, 12, 9);
                }
              }
              ctx.globalAlpha = 1;
              const tex = new THREE.CanvasTexture(c);
              tex.colorSpace = THREE.SRGBColorSpace;
              return tex;
            }

            const roadTex = makeRoadTexture();
            const cyanTex = makeFacadeTexture('#38BDF8');
            const emeraldTex = makeFacadeTexture('#34D399');
            const dangerTex = makeFacadeTexture('#F87171');

            // Three-point lighting
            const hemi = new THREE.HemisphereLight(0x93C5FD, 0x090D16, 0.9);
            scene.add(hemi);

            const sun = new THREE.DirectionalLight(0xFFF7ED, 1.85);
            sun.position.set(16, 28, 18);
            sun.castShadow = true;
            sun.shadow.mapSize.set(1024, 1024);
            sun.shadow.camera.near = 2;
            sun.shadow.camera.far = 85;
            const d = 22;
            sun.shadow.camera.left = -d; sun.shadow.camera.right = d;
            sun.shadow.camera.top = d; sun.shadow.camera.bottom = -d;
            scene.add(sun);

            const rim = new THREE.DirectionalLight(0x0EA5E9, 0.9);
            rim.position.set(-18, 12, -16);
            scene.add(rim);

            // Ground plane + grid ring
            const groundGeo = new THREE.CylinderGeometry(24, 24, 0.4, 48);
            const groundMat = new THREE.MeshStandardMaterial({
              map: roadTex,
              roughness: 0.72,
              metalness: 0.25
            });
            const ground = new THREE.Mesh(groundGeo, groundMat);
            ground.position.y = -0.2;
            ground.receiveShadow = true;
            scene.add(ground);

            const sectorRoot = new THREE.Group();
            const workerRoot = new THREE.Group();
            const truckRoot = new THREE.Group();
            scene.add(sectorRoot);
            scene.add(workerRoot);
            scene.add(truckRoot);

            // Build layered 3D garbage/ops truck group
            function createTruckMesh() {
              const g = new THREE.Group();
              const chassis = new THREE.Mesh(
                new THREE.BoxGeometry(1.4, 0.35, 0.72),
                new THREE.MeshStandardMaterial({ color: 0x0F172A, roughness: 0.5, metalness: 0.6 })
              );
              chassis.position.y = 0.28;
              chassis.castShadow = true;
              g.add(chassis);

              const cab = new THREE.Mesh(
                new THREE.BoxGeometry(0.48, 0.52, 0.68),
                new THREE.MeshStandardMaterial({ color: 0xF59E0B, roughness: 0.35, metalness: 0.3 })
              );
              cab.position.set(0.45, 0.62, 0);
              cab.castShadow = true;
              g.add(cab);

              const drum = new THREE.Mesh(
                new THREE.BoxGeometry(0.86, 0.58, 0.7),
                new THREE.MeshStandardMaterial({ color: 0x10B981, roughness: 0.3, metalness: 0.25 })
              );
              drum.position.set(-0.24, 0.65, 0);
              drum.castShadow = true;
              g.add(drum);

              const beacon = new THREE.Mesh(
                new THREE.SphereGeometry(0.11, 10, 10),
                new THREE.MeshBasicMaterial({ color: 0x38BDF8 })
              );
              beacon.position.set(0.45, 0.96, 0);
              g.add(beacon);

              return g;
            }
            const activeTruck = createTruckMesh();
            truckRoot.add(activeTruck);

            let clickableMeshes = [];
            let sectorPositions = [];
            let rings = [];
            let autoOrbitEnabled = true;

            // Camera spherical damping target/current
            let camTarget = { theta: 0.75, phi: 0.88, radius: 24.0, lookX: 0, lookZ: 0 };
            let camCurrent = { ...camTarget };

            window.setCameraPreset = function(preset) {
              if (preset === 'TOP') {
                camTarget.phi = 0.24; camTarget.radius = 27.0; camTarget.lookX = 0; camTarget.lookZ = 0;
              } else if (preset === 'FOCUS' && sectorPositions.length > 0) {
                const sel = sectorPositions.find(p => p.selected) || sectorPositions[0];
                camTarget.lookX = sel.x; camTarget.lookZ = sel.z; camTarget.phi = 0.82; camTarget.radius = 13.5;
              } else {
                camTarget.phi = 0.88; camTarget.radius = 24.0; camTarget.lookX = 0; camTarget.lookZ = 0;
              }
            };

            window.updateDigitalTwin = function(data) {
              if (!data) return;
              autoOrbitEnabled = !!data.autoOrbit;

              while (sectorRoot.children.length > 0) sectorRoot.remove(sectorRoot.children[0]);
              while (workerRoot.children.length > 0) workerRoot.remove(workerRoot.children[0]);
              clickableMeshes = [];
              sectorPositions = [];
              rings = [];

              const secs = data.sectors || [];
              if (secs.length === 0) return;

              let minLat = Infinity, maxLat = -Infinity, minLng = Infinity, maxLng = -Infinity;
              secs.forEach(s => {
                if (s.lat < minLat) minLat = s.lat;
                if (s.lat > maxLat) maxLat = s.lat;
                if (s.lng < minLng) minLng = s.lng;
                if (s.lng > maxLng) maxLng = s.lng;
              });
              const spanLat = Math.max(maxLat - minLat, 0.015);
              const spanLng = Math.max(maxLng - minLng, 0.015);

              function toWorld(lat, lng) {
                const nx = ((lng - minLng) / spanLng) - 0.5;
                const nz = -(((lat - minLat) / spanLat) - 0.5);
                return { x: nx * 20, z: nz * 20 };
              }

              const routePts = [];
              secs.forEach((s, idx) => {
                const pt = toWorld(s.lat, s.lng);
                sectorPositions.push({ id: s.id, x: pt.x, z: pt.z, selected: !!s.selected });
                routePts.push(new THREE.Vector3(pt.x, 0.2, pt.z));

                const group = new THREE.Group();
                group.position.set(pt.x, 0, pt.z);

                const col = s.selected ? 0x0EA5E9 : (s.critical ? 0xEF4444 : 0x10B981);
                const pad = new THREE.Mesh(
                  new THREE.CylinderGeometry(2.2, 2.4, 0.25, 6),
                  new THREE.MeshStandardMaterial({ color: 0x162238, roughness: 0.4, metalness: 0.5 })
                );
                pad.position.y = 0.125;
                pad.receiveShadow = true;
                pad.userData = { sectorId: s.id };
                group.add(pad);
                clickableMeshes.push(pad);

                const ring = new THREE.Mesh(
                  new THREE.TorusGeometry(2.05, 0.08, 12, 36),
                  new THREE.MeshBasicMaterial({ color: col })
                );
                ring.rotation.x = Math.PI / 2;
                ring.position.y = 0.28;
                group.add(ring);
                rings.push({ mesh: ring, selected: !!s.selected });

                // Procedural skyline cluster per sector
                const mainH = 2.0 + Math.min(5.0, (s.census || 120) / 140) + (s.works || 0) * 0.4;
                const towerTex = s.critical ? dangerTex : (s.selected ? cyanTex : emeraldTex);
                const tower = new THREE.Mesh(
                  new THREE.BoxGeometry(1.15, mainH, 1.15),
                  new THREE.MeshStandardMaterial({ map: towerTex, roughness: 0.35, metalness: 0.45 })
                );
                tower.position.set(-0.4, 0.25 + mainH / 2, -0.35);
                tower.castShadow = true;
                tower.userData = { sectorId: s.id };
                group.add(tower);
                clickableMeshes.push(tower);

                const subH = 1.2 + Math.min(2.8, (s.wastePct || 50) / 35);
                const subTower = new THREE.Mesh(
                  new THREE.BoxGeometry(0.85, subH, 0.85),
                  new THREE.MeshStandardMaterial({ color: col, roughness: 0.4, metalness: 0.35 })
                );
                subTower.position.set(0.65, 0.25 + subH / 2, 0.45);
                subTower.castShadow = true;
                subTower.userData = { sectorId: s.id };
                group.add(subTower);
                clickableMeshes.push(subTower);

                sectorRoot.add(group);
              });

              if (routePts.length >= 2) {
                const lineGeo = new THREE.BufferGeometry().setFromPoints(routePts);
                const lineMat = new THREE.LineBasicMaterial({ color: 0x38BDF8, transparent: true, opacity: 0.7 });
                sectorRoot.add(new THREE.Line(lineGeo, lineMat));

                const phase = Math.max(0, Math.min(0.999, data.truckPhase || 0.2));
                const scaled = phase * (routePts.length - 1);
                const idx = Math.floor(scaled);
                const t = scaled - idx;
                const a = routePts[idx];
                const b = routePts[Math.min(idx + 1, routePts.length - 1)];
                activeTruck.position.set(
                  a.x + (b.x - a.x) * t,
                  0.05,
                  a.z + (b.z - a.z) * t
                );
                activeTruck.rotation.y = -Math.atan2(b.z - a.z, b.x - a.x);
              }

              (data.workers || []).forEach(w => {
                const wp = toWorld(w.lat, w.lng);
                const beacon = new THREE.Mesh(
                  new THREE.ConeGeometry(0.28, 0.8, 8),
                  new THREE.MeshStandardMaterial({ color: 0xF59E0B, emissive: 0x92400E, roughness: 0.3 })
                );
                beacon.position.set(wp.x, 0.6, wp.z);
                beacon.rotation.x = Math.PI;
                workerRoot.add(beacon);
              });
            };

            // Touch / Pointer Drag + Pinch + Tap Raycast
            const raycaster = new THREE.Raycaster();
            const pointer = new THREE.Vector2();
            let pointers = new Map();
            let lastDist = 0;
            let downPos = null;
            let moved = false;

            renderer.domElement.addEventListener('pointerdown', (e) => {
              pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
              if (pointers.size === 1) {
                downPos = { x: e.clientX, y: e.clientY };
                moved = false;
              } else if (pointers.size === 2) {
                const pts = Array.from(pointers.values());
                lastDist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
              }
            });

            renderer.domElement.addEventListener('pointermove', (e) => {
              const prev = pointers.get(e.pointerId);
              if (!prev) return;
              const dx = e.clientX - prev.x;
              const dy = e.clientY - prev.y;
              pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });

              if (pointers.size === 1) {
                if (downPos && Math.hypot(e.clientX - downPos.x, e.clientY - downPos.y) > 8) {
                  moved = true;
                }
                camTarget.theta -= dx * 0.009;
                camTarget.phi = Math.max(0.2, Math.min(1.38, camTarget.phi - dy * 0.007));
              } else if (pointers.size === 2) {
                moved = true;
                const pts = Array.from(pointers.values());
                const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
                if (lastDist > 0) {
                  camTarget.radius = Math.max(9, Math.min(42, camTarget.radius - (dist - lastDist) * 0.05));
                }
                lastDist = dist;
              }
            });

            renderer.domElement.addEventListener('pointerup', (e) => {
              if (!moved && pointers.size === 1 && downPos) {
                const rect = renderer.domElement.getBoundingClientRect();
                pointer.x = ((e.clientX - rect.left) / rect.width) * 2 - 1;
                pointer.y = -((e.clientY - rect.top) / rect.height) * 2 + 1;
                raycaster.setFromCamera(pointer, camera);
                const hits = raycaster.intersectObjects(clickableMeshes, false);
                if (hits.length > 0 && hits[0].object.userData.sectorId) {
                  const sid = hits[0].object.userData.sectorId;
                  if (window.Nexus3DBridge && window.Nexus3DBridge.selectSector) {
                    window.Nexus3DBridge.selectSector(sid);
                  }
                }
              }
              pointers.delete(e.pointerId);
              lastDist = 0;
            });

            renderer.domElement.addEventListener('pointercancel', (e) => {
              pointers.delete(e.pointerId);
              lastDist = 0;
            });

            window.addEventListener('resize', () => {
              camera.aspect = window.innerWidth / Math.max(window.innerHeight, 1);
              camera.updateProjectionMatrix();
              renderer.setSize(window.innerWidth, window.innerHeight);
            });

            const clock = new THREE.Clock();
            function animate() {
              requestAnimationFrame(animate);
              const dt = Math.min(clock.getDelta(), 0.1);
              const elapsed = clock.elapsedTime;

              if (autoOrbitEnabled && pointers.size === 0) {
                camTarget.theta += dt * 0.14;
              }

              const damp = 1 - Math.exp(-6.5 * dt);
              camCurrent.theta += (camTarget.theta - camCurrent.theta) * damp;
              camCurrent.phi += (camTarget.phi - camCurrent.phi) * damp;
              camCurrent.radius += (camTarget.radius - camCurrent.radius) * damp;
              camCurrent.lookX += (camTarget.lookX - camCurrent.lookX) * damp;
              camCurrent.lookZ += (camTarget.lookZ - camCurrent.lookZ) * damp;

              camera.position.set(
                camCurrent.lookX + camCurrent.radius * Math.sin(camCurrent.phi) * Math.cos(camCurrent.theta),
                camCurrent.radius * Math.cos(camCurrent.phi),
                camCurrent.lookZ + camCurrent.radius * Math.sin(camCurrent.phi) * Math.sin(camCurrent.theta)
              );
              camera.lookAt(camCurrent.lookX, 1.0, camCurrent.lookZ);

              rings.forEach((r, idx) => {
                const s = r.selected ? 1.0 + Math.sin(elapsed * 4.0) * 0.08 : 1.0 + Math.sin(elapsed * 2.0 + idx) * 0.03;
                r.mesh.scale.set(s, s, 1);
              });

              renderer.render(scene, camera);
            }
            animate();
          })();
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    Box(modifier = modifier.testTag("city_smart_3d_twin")) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    addJavascriptInterface(CitySmart3DBridge(onSelectSector), "Nexus3DBridge")
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            pageLoaded = true
                            view?.evaluateJavascript(
                                "window.updateDigitalTwin && window.updateDigitalTwin($scenePayload);",
                                null
                            )
                        }
                    }
                    webViewRef = this
                    loadDataWithBaseURL("https://cdn.jsdelivr.net", htmlScene, "text/html", "UTF-8", null)
                }
            }
        )

        // Compact collapsible 3D HUD overlay (well under 15% of viewport)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedVisibility(visible = controlsExpanded) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = NexusBg.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                webViewRef?.evaluateJavascript("window.setCameraPreset && window.setCameraPreset('TOP');", null)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.ViewInAr, null, tint = AccentCyan, modifier = Modifier.size(12.dp))
                                Text("Cenit", fontFamily = JetBrainsMono, fontSize = 9.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            color = NexusBg.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                webViewRef?.evaluateJavascript("window.setCameraPreset && window.setCameraPreset('FOCUS');", null)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.CenterFocusStrong, null, tint = AccentEmerald, modifier = Modifier.size(12.dp))
                                Text("Sector", fontFamily = JetBrainsMono, fontSize = 9.sp, color = AccentEmerald, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            color = if (autoOrbit) AccentViolet.copy(alpha = 0.9f) else NexusBg.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentViolet),
                            modifier = Modifier.clickable { autoOrbit = !autoOrbit }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.Autorenew,
                                    null,
                                    tint = if (autoOrbit) NexusBg else AccentViolet,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    "Órbita",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 9.sp,
                                    color = if (autoOrbit) NexusBg else AccentViolet,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = NexusBg.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable { controlsExpanded = !controlsExpanded }
                        .testTag("toggle_3d_controls_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("3D", fontFamily = JetBrainsMono, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                        Icon(
                            if (controlsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Controles 3D",
                            tint = AccentCyan,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
