package com.netshield.ui;

import com.netshield.model.AlertLevel;
import com.netshield.service.ThreatDetectorService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tab 7: Simulador Educativo de Vulnerabilidades y Defensas Reversibles.
 * <p>
 * Entorno 100% simulado en memoria para enseñanza universitaria. Demuestra cómo
 * distintas malas configuraciones o ataques en capas clave (interfaces, ARP/DNS,
 * firewall, saturación y servicios críticos) exponen una red, y cómo aplicar
 * medidas defensivas de forma segura y reversible sin ejecutar comandos sobre
 * el sistema operativo real ni afectar la conexión a Internet del equipo.
 * </p>
 */
public class DefenseSimulatorTab {

    private static class DefenseScenario {
        final int id;
        final String title;
        final String vulnerableLabel;
        final String safeLabel;
        final String riskExplanation;
        final String preventionGuide;
        final String vulnerableArtifact;
        final String safeArtifact;
        final int riskPort;
        final double latencyImpactMs;

        boolean exposed = false;
        Label statusBadge;
        Label artifactLabel;
        Button toggleBtn;

        DefenseScenario(int id, String title, String vulnerableLabel, String safeLabel,
                        String riskExplanation, String preventionGuide,
                        String vulnerableArtifact, String safeArtifact,
                        int riskPort, double latencyImpactMs) {
            this.id = id;
            this.title = title;
            this.vulnerableLabel = vulnerableLabel;
            this.safeLabel = safeLabel;
            this.riskExplanation = riskExplanation;
            this.preventionGuide = preventionGuide;
            this.vulnerableArtifact = vulnerableArtifact;
            this.safeArtifact = safeArtifact;
            this.riskPort = riskPort;
            this.latencyImpactMs = latencyImpactMs;
        }
    }

    private final Tab tab;
    private VBox rootContainer;

    private final Label lblResilienceScore = new Label("100%");
    private final Label lblResilienceSub = new Label("Estado: RED PROTEGIDA");
    private final Label lblExposedCount = new Label("0 / 5");
    private final Label lblExposedSub = new Label("Todas las capas mitigadas");
    private final Label lblSimLatency = new Label("1.2 ms");
    private final Label lblSimLatencySub = new Label("Enlace virtual estable");
    private final Label lblSandboxMode = new Label("SIMULADO");
    private final Label lblSandboxSub = new Label("Cero cambios al SO / red real");

    private final TextArea txtEduLog = new TextArea();
    private final List<DefenseScenario> scenarios = new ArrayList<>();

    public DefenseSimulatorTab() {
        this.tab = new Tab("Simulador de Defensa");
        this.tab.setClosable(false);

        initScenarios();
        buildUI();
    }

    private void initScenarios() {
        scenarios.add(new DefenseScenario(
                1,
                "1. Interfaces y Adaptadores de Red (Simulación de Segmentación)",
                "EXPUESTO (Sin VLAN)",
                "PROTEGIDO (Segmentado)",
                "Cuando una interfaz de red permanece en red plana sin segmentación ni deshabilitación de protocolos heredados, cualquier host vecino puede enumerar servicios locales.",
                "Cómo evitarlo: Aplicar segmentación VLAN y deshabilitar protocolos heredados innecesarios en políticas de red (aquí simulado sin tocar netsh ni ipconfig).",
                "Adaptador Virtual eth0-sim [192.168.10.25] -> NetBIOS + SMBv1 habilitados, sin aislamiento de subred.",
                "Adaptador Virtual eth0-sim [192.168.10.25] -> Aislamiento VLAN-30 activo, solo tráfico autorizado.",
                139,
                8.5
        ));

        scenarios.add(new DefenseScenario(
                2,
                "2. Integridad ARP, Rutas y DNS (Simulación Anti-Spoofing)",
                "ALTERADO (Spoofing Sim.)",
                "ÍNTEGRO (DAI + DNSSEC)",
                "Un atacante en la misma LAN podría enviar respuestas ARP falsas o manipular la resolución DNS para interceptar tráfico (Man-in-the-Middle).",
                "Cómo evitarlo: Habilitar Dynamic ARP Inspection (DAI) en switches y validación DNSSEC (simulado en memoria; jamás altera caché ARP ni archivo hosts real).",
                "ARP Virtual: 192.168.10.1 -> DE:AD:BE:EF:00:99 [CONFLICTO] | DNS Virtual: portal.edu -> 10.99.99.5",
                "ARP Virtual: 192.168.10.1 -> AA:BB:CC:10:00:01 [VERIFICADA] | DNS Virtual: portal.edu -> 192.168.10.10",
                53,
                24.0
        ));

        scenarios.add(new DefenseScenario(
                3,
                "3. Firewall y Control de Puertos (Simulación Zero-Trust)",
                "PERMISIVO (Allow All)",
                "ENDURECIDO (Zero-Trust)",
                "Dejar abiertos puertos administrativos o de bases de datos (Telnet 23, SMB 445, MySQL 3306) permite escaneos y explotación remota directa.",
                "Cómo evitarlo: Aplicar política 'Deny-by-Default' permitiendo solo puertos esenciales en el cortafuegos perimetral (simulado sin tocar Windows Firewall).",
                "Reglas Firewall Virtual: [23/Telnet: OPEN] [445/SMB: OPEN] [3306/MySQL: OPEN] [8082/Anom: OPEN]",
                "Reglas Firewall Virtual: [23: DROP] [445: DROP] [3306: 127.0.0.1 ONLY] [443/HTTPS: ALLOW]",
                445,
                14.0
        ));

        scenarios.add(new DefenseScenario(
                4,
                "4. Control de Tasa y Protección Anti-Saturación (Rate-Limiting)",
                "SIN LÍMITE (Saturado)",
                "PROTEGIDO (Token Bucket)",
                "Sin límites de concurrencia por IP ni SYN Cookies, una ráfaga repentina de solicitudes agota las colas de sockets y degrada el servicio para usuarios legítimos.",
                "Cómo evitarlo: Configurar Rate-Limiting (Token Bucket), timeouts cortos y SYN Cookies en servidor/balanceador (simulado sin generar tráfico real a la red).",
                "Cola Virtual: 94% ocupada | Ráfaga simulada: 4,800 req/s sin control | Pérdida estimada: 38%",
                "Cola Virtual: 12% ocupada | Rate-Limiter activo (máx. 100 req/s por IP) | Pérdida: 0%",
                8082,
                165.0
        ));

        scenarios.add(new DefenseScenario(
                5,
                "5. Servicios Críticos de Red: DHCP, DNS y WLAN (Resiliencia)",
                "DEGRADADO (Starvation)",
                "ESTABLE (DHCP Snooping)",
                "La suplantación o agotamiento de concesiones DHCP (DHCP Starvation) o puntos de acceso falsos impide que los clientes obtengan conectividad válida.",
                "Cómo evitarlo: Activar DHCP Snooping, Port Security (límite de MAC por puerto) y WPA3-Enterprise (simulado sin reiniciar servicios reales de Windows).",
                "DHCP-Sim: Pool 98% agotado por MACs falsas | DNS-Sim: Timeout elevado | WLAN-Sim: Rogue AP detectado",
                "DHCP-Sim: Snooping activo (puertos no confiables bloqueados) | DNS-Sim: OK | WLAN-Sim: Autenticación 802.1X",
                67,
                42.0
        ));
    }

    private void buildUI() {
        rootContainer = new VBox(12);
        rootContainer.setPadding(new Insets(12));

        // 1. Banner de Seguridad y Botones Globales Reversibles
        VBox headerCard = new VBox(8);
        headerCard.getStyleClass().add("card");
        headerCard.setPadding(new Insets(10, 14, 10, 14));

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Simulador Educativo de Vulnerabilidades y Defensas (Reversible)");
        lblTitle.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #89b4fa;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSimulateAll = new Button("Simular Todos los Riesgos");
        btnSimulateAll.getStyleClass().add("button-danger");
        btnSimulateAll.setGraphic(UiUtil.icon(UiUtil.PATH_WARNING, "#11111b", 13));
        btnSimulateAll.setOnAction(e -> setAllExposed(true));

        Button btnRevertAll = new Button("Revertir Todo al Estado Seguro");
        btnRevertAll.getStyleClass().add("button-success");
        btnRevertAll.setGraphic(UiUtil.icon(UiUtil.PATH_REFRESH, "#11111b", 13));
        btnRevertAll.setOnAction(e -> setAllExposed(false));

        topRow.getChildren().addAll(
                UiUtil.icon(UiUtil.PATH_SHIELD, "#89b4fa", 16),
                lblTitle,
                spacer,
                btnSimulateAll,
                btnRevertAll
        );

        Label lblSafetyNote = new Label(
                "ENTORNO 100% SIMULADO PARA ESTUDIANTES: Ninguna acción altera interfaces reales, tabla ARP, rutas, DNS, Windows Firewall ni servicios del sistema."
        );
        lblSafetyNote.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 11px; -fx-font-weight: bold;");
        lblSafetyNote.setWrapText(true);

        headerCard.getChildren().addAll(topRow, lblSafetyNote);

        // 2. Tarjetas KPI de Resiliencia Simulada
        HBox kpiRow = new HBox(10);
        kpiRow.getChildren().addAll(
                UiUtil.metricCard("ÍNDICE DE RESILIENCIA", lblResilienceScore, lblResilienceSub, "#a6e3a1",
                        UiUtil.icon(UiUtil.PATH_SHIELD, "#a6e3a1", 14)),
                UiUtil.metricCard("CAPAS EXPUESTAS", lblExposedCount, lblExposedSub, "#f38ba8",
                        UiUtil.icon(UiUtil.PATH_WARNING, "#f38ba8", 14)),
                UiUtil.metricCard("LATENCIA SIMULADA", lblSimLatency, lblSimLatencySub, "#89b4fa",
                        UiUtil.icon(UiUtil.PATH_SPEED, "#89b4fa", 14)),
                UiUtil.metricCard("MODO DE AISLAMIENTO", lblSandboxMode, lblSandboxSub, "#cba6f7",
                        UiUtil.icon(UiUtil.PATH_CHECK, "#cba6f7", 14))
        );

        // 3. Cuerpo Dividido: Izquierda (5 Escenarios Reversibles) | Derecha (Bitácora Didáctica)
        HBox mainSplit = new HBox(12);
        VBox.setVgrow(mainSplit, Priority.ALWAYS);

        VBox scenariosListBox = new VBox(10);
        scenariosListBox.setPadding(new Insets(2, 6, 2, 2));
        for (DefenseScenario sc : scenarios) {
            scenariosListBox.getChildren().add(buildScenarioCard(sc));
        }

        ScrollPane scrollScenarios = new ScrollPane(scenariosListBox);
        scrollScenarios.setFitToWidth(true);
        scrollScenarios.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        HBox.setHgrow(scrollScenarios, Priority.ALWAYS);
        scrollScenarios.setPrefWidth(740);

        VBox logCard = new VBox(8);
        logCard.getStyleClass().add("card");
        logCard.setPrefWidth(420);
        logCard.setMinWidth(350);

        HBox logHeader = new HBox(8);
        logHeader.setAlignment(Pos.CENTER_LEFT);
        Label lblLogTitle = new Label("Bitácora Didáctica (Riesgo vs. Defensa)");
        lblLogTitle.setStyle("-fx-text-fill: #cba6f7; -fx-font-weight: bold; -fx-font-size: 12px;");
        Region logSpacer = new Region();
        HBox.setHgrow(logSpacer, Priority.ALWAYS);
        Button btnClearLog = new Button("Limpiar");
        btnClearLog.getStyleClass().add("button-secondary");
        btnClearLog.setStyle("-fx-padding: 3 8; -fx-font-size: 10px;");
        btnClearLog.setOnAction(e -> txtEduLog.clear());
        logHeader.getChildren().addAll(lblLogTitle, logSpacer, btnClearLog);

        txtEduLog.setEditable(false);
        txtEduLog.setWrapText(true);
        txtEduLog.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 11px; -fx-text-fill: #cdd6f4;");
        VBox.setVgrow(txtEduLog, Priority.ALWAYS);

        logCard.getChildren().addAll(logHeader, txtEduLog);
        mainSplit.getChildren().addAll(scrollScenarios, logCard);

        rootContainer.getChildren().addAll(headerCard, kpiRow, mainSplit);
        tab.setContent(rootContainer);

        refreshDashboardMetrics();
        logEdu("Simulador inicializado en estado seguro (100% protegido). Active cualquier escenario para estudiar su impacto y revertirlo.");
    }

    private VBox buildScenarioCard(DefenseScenario sc) {
        VBox card = new VBox(7);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(11, 14, 11, 14));

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label(sc.title);
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #89b4fa;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        sc.statusBadge = UiUtil.badge("● " + sc.safeLabel, "open");

        sc.toggleBtn = new Button("Simular Vulnerabilidad");
        sc.toggleBtn.getStyleClass().add("button-secondary");
        sc.toggleBtn.setStyle("-fx-padding: 5 11; -fx-font-size: 11px;");
        sc.toggleBtn.setOnAction(e -> toggleScenario(sc));

        topRow.getChildren().addAll(lblTitle, spacer, sc.statusBadge, sc.toggleBtn);

        Label lblRisk = new Label("Riesgo: " + sc.riskExplanation);
        lblRisk.setStyle("-fx-text-fill: #bac2de; -fx-font-size: 11px;");
        lblRisk.setWrapText(true);

        Label lblDefense = new Label(sc.preventionGuide);
        lblDefense.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 11px;");
        lblDefense.setWrapText(true);

        sc.artifactLabel = new Label("Estado Virtual: " + sc.safeArtifact);
        sc.artifactLabel.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 10.5px; -fx-text-fill: #94e2d5; -fx-background-color: #14141e; -fx-padding: 6 9; -fx-background-radius: 6;");
        sc.artifactLabel.setWrapText(true);
        sc.artifactLabel.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(topRow, lblRisk, lblDefense, sc.artifactLabel);
        return card;
    }

    private void toggleScenario(DefenseScenario sc) {
        applyScenarioState(sc, !sc.exposed, true);
        refreshDashboardMetrics();
    }

    private void setAllExposed(boolean expose) {
        for (DefenseScenario sc : scenarios) {
            if (sc.exposed != expose) {
                applyScenarioState(sc, expose, false);
            }
        }
        refreshDashboardMetrics();
        if (expose) {
            logEdu("⚠️ SIMULACIÓN MASIVA: Todas las capas virtuales pasaron a estado vulnerable para demostrar exposición integral.");
        } else {
            logEdu("↺ REVERSIÓN GLOBAL: Todas las capas virtuales restauradas al 100% de estado seguro sin cambios al sistema real.");
        }
    }

    private void applyScenarioState(DefenseScenario sc, boolean expose, boolean logIndividual) {
        sc.exposed = expose;
        if (expose) {
            sc.statusBadge.setText("▲ " + sc.vulnerableLabel);
            sc.statusBadge.getStyleClass().setAll("label", "badge", "badge-critical");
            sc.artifactLabel.setText("Estado Virtual [EXPUESTO]: " + sc.vulnerableArtifact);
            sc.artifactLabel.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 10.5px; -fx-text-fill: #f38ba8; -fx-background-color: #241520; -fx-padding: 6 9; -fx-background-radius: 6;");
            sc.toggleBtn.setText("↺ Revertir / Aplicar Defensa");
            sc.toggleBtn.getStyleClass().setAll("button", "button-success");
            sc.toggleBtn.setStyle("-fx-padding: 5 11; -fx-font-size: 11px;");

            if (logIndividual) {
                logEdu("▲ [EXPOSICIÓN SIMULADA] " + sc.title + "\n   Impacto: " + sc.vulnerableArtifact);
            }

            ThreatDetectorService.getInstance().recordAlert(
                    "Simulador-127.0.0.1",
                    sc.riskPort,
                    "[SIMULADO] " + sc.title,
                    AlertLevel.WARNING,
                    "Escenario educativo activado: " + sc.vulnerableArtifact,
                    sc.preventionGuide
            );
        } else {
            sc.statusBadge.setText("● " + sc.safeLabel);
            sc.statusBadge.getStyleClass().setAll("label", "badge", "badge-open");
            sc.artifactLabel.setText("Estado Virtual [PROTEGIDO]: " + sc.safeArtifact);
            sc.artifactLabel.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 10.5px; -fx-text-fill: #94e2d5; -fx-background-color: #14141e; -fx-padding: 6 9; -fx-background-radius: 6;");
            sc.toggleBtn.setText("Simular Vulnerabilidad");
            sc.toggleBtn.getStyleClass().setAll("button", "button-secondary");
            sc.toggleBtn.setStyle("-fx-padding: 5 11; -fx-font-size: 11px;");

            if (logIndividual) {
                logEdu("✓ [REVERTIDO / MITIGADO] " + sc.title + "\n   Defensa: " + sc.safeArtifact);
            }
        }
    }

    private void refreshDashboardMetrics() {
        int exposedCount = 0;
        double simLatency = 1.2;

        for (DefenseScenario sc : scenarios) {
            if (sc.exposed) {
                exposedCount++;
                simLatency += sc.latencyImpactMs;
            }
        }

        int total = scenarios.size();
        int score = Math.max(0, 100 - (exposedCount * (100 / total)));

        lblResilienceScore.setText(score + "%");
        lblExposedCount.setText(exposedCount + " / " + total);
        lblSimLatency.setText(String.format("%.1f ms", simLatency));

        if (exposedCount == 0) {
            lblResilienceScore.setStyle("-fx-text-fill: #a6e3a1;");
            lblResilienceSub.setText("Estado: RED PROTEGIDA");
            lblExposedSub.setText("Todas las capas mitigadas");
            lblSimLatencySub.setText("Enlace virtual estable");
        } else if (exposedCount <= 2) {
            lblResilienceScore.setStyle("-fx-text-fill: #fab387;");
            lblResilienceSub.setText("Estado: EN RIESGO MODERADO");
            lblExposedSub.setText("Requiere aplicar mitigación");
            lblSimLatencySub.setText("Degradación simulada moderada");
        } else {
            lblResilienceScore.setStyle("-fx-text-fill: #f38ba8;");
            lblResilienceSub.setText("Estado: VULNERABILIDAD CRÍTICA");
            lblExposedSub.setText("Múltiples vectores expuestos");
            lblSimLatencySub.setText("Congestión / riesgo severo simulado");
        }
    }

    private void logEdu(String msg) {
        String ts = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        txtEduLog.appendText(String.format("[%s] %s%n%n", ts, msg));
    }

    public Tab getTab() { return tab; }
    public VBox getRoot() { return rootContainer; }
}
