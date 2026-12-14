// Astah Script Editor (JavaScript). Builds the Swing dashboard class diagram in the open project.
var Point2D = Java.type("java.awt.geom.Point2D");
var TM = Java.type("com.change_vision.jude.api.inf.editor.TransactionManager");
var MEF = Java.type("com.change_vision.jude.api.inf.editor.ModelEditorFactory");
var pa = astah;
var bme = MEF.getBasicModelEditor();
var C = {};
var LINKS = [];
function cls(p, n) { if (C[n]) return C[n]; return C[n] = bme.createClass(p, n); }
function iface(p, n) { if (C[n]) return C[n]; return C[n] = bme.createInterface(p, n); }
function enm(p, n) { var e = C[n] || (C[n] = bme.createEnumeration(p, n));
  for (var i = 2; i < arguments.length; i++) bme.createEnumerationLiteral(e, arguments[i]); return e; }
function attr(c, vis, name, type, st) { var a = bme.createAttribute(c, name, type); a.setVisibility(vis); if (st) a.setStatic(true); }
function op(c, vis, name, ret, st) { var o = bme.createOperation(c, name, ret); o.setVisibility(vis); if (st) o.setStatic(true);
  for (var i = 5; i < arguments.length; i++) { var kv = arguments[i].split(":"); bme.createParameter(o, kv[0], kv.slice(1).join(":")); } return o; }
function link(e, from, to) { LINKS.push([e, from, to]); }
function assoc(from, to, role, mult) {
  var a = bme.createAssociation(C[from], C[to], "", "", role);
  var ends = a.getMemberEnds();
  for (var i = 0; i < ends.length; i++) {
    if (ends[i].getType() == C[to]) { ends[i].setNavigability("Navigable"); ends[i].setVisibility("private"); if (mult) ends[i].setMultiplicityString(mult); }
    else ends[i].setNavigability("Non_Navigable");
  }
  LINKS.push([a, from, to]);
}
try {
  TM.beginTransaction();
  var p = bme.createPackage(pa.getProject(), "edu.calpoly.csc3100.smarthome.dashboard");
      var PUB = "public", PRI = "private";
      ["DashboardMain","DashboardTopics","MqttCommandPublisher","MqttStatusSubscriber","DashboardController","DashboardFrame","RoomLightPanel","LightSwitch","ThermostatPanel","ThermostatStatus","LightPayloads","ThermostatPayloads"].forEach(function(n){ cls(p, n); });
      ["CommandPublisher","StatusSubscriber","StatusMessageObserver","DashboardView"].forEach(function(n){ iface(p, n); });
      C["LightState"] = bme.createEnumeration(p, "LightState");
      C["ThermostatMode"] = bme.createEnumeration(p, "ThermostatMode");

      var main = cls(p, "DashboardMain");
      op(main, PUB, "main", "void", true, "args:String[]");
      op(main, PRI, "connectInBackground", "void", true, "broker:String", "topics:DashboardTopics", "frame:DashboardFrame", "closed:AtomicBoolean", "resources:AtomicReference<AutoCloseable>");

      var topics = cls(p, "DashboardTopics");
      ["DEFAULT_BROKER", "DEFAULT_ROOT", "THERMOSTAT_SET", "THERMOSTAT_STATUS"].forEach(function(k){ attr(topics, PUB, k, "String", true); });
      attr(topics, PUB, "ROOMS", "List<String>", true);
      attr(topics, PRI, "root", "String", false);
      op(topics, PUB, "brokerFromEnv", "String", true, "env:Map<String,String>");
      op(topics, PUB, "rootFromEnv", "String", true, "env:Map<String,String>");
      op(topics, PUB, "root", "String", false);
      op(topics, PUB, "lightSet", "String", false, "room:String");
      op(topics, PUB, "lightStatus", "String", false, "room:String");
      op(topics, PUB, "allLightStatus", "String", false);
      op(topics, PUB, "roomFromLightStatusTopic", "Optional<String>", false, "topic:String");

      var cmdPub = iface(p, "CommandPublisher");
      op(cmdPub, PUB, "publish", "void", false, "topic:String", "payload:String");
      op(cmdPub, PUB, "close", "void", false);
      var statSub = iface(p, "StatusSubscriber");
      op(statSub, PUB, "subscribe", "void", false, "observer:StatusMessageObserver");
      op(statSub, PUB, "close", "void", false);
      var obs = iface(p, "StatusMessageObserver");
      op(obs, PUB, "onMessage", "void", false, "topic:String", "payload:String");
      var view = iface(p, "DashboardView");
      op(view, PUB, "updateRoomState", "void", false, "room:String", "state:LightState");
      op(view, PUB, "updateThermostat", "void", false, "status:ThermostatStatus");
      op(view, PUB, "updateConnectionStatus", "void", false, "connected:boolean", "message:String");
      op(view, PUB, "showActivity", "void", false, "message:String", "error:boolean");

      var mqttPub = cls(p, "MqttCommandPublisher");
      attr(mqttPub, PRI, "client", "MqttClient", false);
      op(mqttPub, PUB, "publish", "void", false, "topic:String", "payload:String");
      op(mqttPub, PUB, "isConnected", "boolean", false);
      op(mqttPub, PUB, "close", "void", false);
      var mqttSub = cls(p, "MqttStatusSubscriber");
      attr(mqttSub, PRI, "client", "MqttClient", false);
      op(mqttSub, PUB, "subscribe", "void", false, "observer:StatusMessageObserver");
      op(mqttSub, PUB, "close", "void", false);

      var ctl = cls(p, "DashboardController");
      attr(ctl, PRI, "uiExecutor", "Executor", false);
      attr(ctl, PRI, "roomStates", "Map<String,LightState>", false);
      op(ctl, PUB, "start", "void", false);
      op(ctl, PUB, "roomState", "LightState", false, "room:String");
      op(ctl, PUB, "setLight", "void", false, "room:String", "state:LightState");
      op(ctl, PUB, "toggleLight", "void", false, "room:String");
      op(ctl, PUB, "setThermostat", "void", false, "target:double", "current:double", "mode:ThermostatMode");
      op(ctl, PUB, "thermostatStatus", "Optional<ThermostatStatus>", false);
      op(ctl, PUB, "handleIncomingStatus", "boolean", false, "topic:String", "payload:String");
      op(ctl, PUB, "close", "void", false);

      var frame = cls(p, "DashboardFrame");
      attr(frame, PRI, "connectionLabel", "JLabel", false);
      attr(frame, PRI, "activityLabel", "JLabel", false);
      op(frame, PUB, "bindController", "void", false, "controller:DashboardController");
      op(frame, PUB, "updateRoomState", "void", false, "room:String", "state:LightState");
      op(frame, PUB, "updateThermostat", "void", false, "status:ThermostatStatus");
      op(frame, PUB, "updateConnectionStatus", "void", false, "connected:boolean", "message:String");
      op(frame, PUB, "showActivity", "void", false, "message:String", "error:boolean");

      var room = cls(p, "RoomLightPanel");
      attr(room, PRI, "roomKey", "String", false);
      attr(room, PRI, "statusBadge", "JLabel", false);
      op(room, PUB, "roomKey", "String", false);
      op(room, PUB, "currentState", "LightState", false);
      op(room, PUB, "badgeText", "String", false);
      op(room, PUB, "setLightState", "void", false, "state:LightState");
      op(room, PUB, "setControlsEnabled", "void", false, "enabled:boolean");

      var sw = cls(p, "LightSwitch");
      attr(sw, PRI, "onClick", "Runnable", false);
      op(sw, PUB, "doClick", "void", false);
      op(sw, PUB, "setState", "void", false, "state:LightState");
      op(sw, PUB, "state", "LightState", false);
      op(sw, PUB, "setEnabled", "void", false, "enabled:boolean");
      op(sw, "protected", "paintComponent", "void", false, "g:Graphics");

      var tp = cls(p, "ThermostatPanel");
      attr(tp, PRI, "targetSpinner", "JSpinner", false);
      attr(tp, PRI, "currentSpinner", "JSpinner", false);
      attr(tp, PRI, "modeCombo", "JComboBox<ThermostatMode>", false);
      attr(tp, PRI, "applyButton", "JButton", false);
      attr(tp, PRI, "reportedLabel", "JLabel", false);
      op(tp, PUB, "setStatus", "void", false, "status:ThermostatStatus");
      op(tp, PUB, "setControlsEnabled", "void", false, "enabled:boolean");
      var handler = bme.createInterface(tp, "CommandHandler");
      C["ThermostatPanel.CommandHandler"] = handler;
      op(handler, PUB, "send", "void", false, "target:double", "current:double", "mode:ThermostatMode");

      var ts = cls(p, "ThermostatStatus");
      ts.addStereotype("record");
      attr(ts, PRI, "temperature", "double", false);
      op(ts, PUB, "temperature", "double", false);
      op(ts, PUB, "mode", "ThermostatMode", false);

      var lp = cls(p, "LightPayloads");
      op(lp, PUB, "commandJson", "String", true, "state:LightState");
      op(lp, PUB, "parseStatusJson", "Optional<LightState>", true, "json:String");
      var tpay = cls(p, "ThermostatPayloads");
      op(tpay, PUB, "commandJson", "String", true, "target:double", "current:double", "mode:ThermostatMode");
      op(tpay, PUB, "parseStatusJson", "Optional<ThermostatStatus>", true, "json:String");
      op(tpay, PRI, "fromJson", "Optional<ThermostatStatus>", true, "root:JsonNode");
      op(tpay, PRI, "readTemperature", "OptionalDouble", true, "root:JsonNode");
      op(tpay, PRI, "readMode", "Optional<ThermostatMode>", true, "root:JsonNode");

      var ls = enm(p, "LightState", "UNKNOWN", "ON", "OFF");
      op(ls, PUB, "fromWireValue", "Optional<LightState>", true, "value:String");
      enm(p, "ThermostatMode", "NORMAL", "ENERGY_SAVING");

      // Realizations (client implements supplier)
      link(bme.createRealization(mqttPub, cmdPub, ""), "MqttCommandPublisher", "CommandPublisher");
      link(bme.createRealization(mqttSub, statSub, ""), "MqttStatusSubscriber", "StatusSubscriber");
      link(bme.createRealization(frame, view, ""), "DashboardFrame", "DashboardView");
      // Associations (fields)
      assoc("DashboardController", "DashboardTopics", "topics", "1");
      assoc("DashboardController", "CommandPublisher", "publisher", "1");
      assoc("DashboardController", "StatusSubscriber", "subscriber", "1");
      assoc("DashboardController", "DashboardView", "view", "1");
      assoc("DashboardController", "ThermostatStatus", "thermostatStatus", "0..1");
      assoc("MqttStatusSubscriber", "DashboardTopics", "topics", "1");
      assoc("MqttStatusSubscriber", "StatusMessageObserver", "observer", "0..1");
      assoc("DashboardFrame", "RoomLightPanel", "roomPanels", "3");
      assoc("DashboardFrame", "ThermostatPanel", "thermostatPanel", "1");
      assoc("DashboardFrame", "ThermostatPanel.CommandHandler", "thermostatHandler", "0..1");
      assoc("RoomLightPanel", "LightSwitch", "lightSwitch", "1");
      assoc("RoomLightPanel", "LightState", "currentState", "1");
      assoc("LightSwitch", "LightState", "state", "1");
      assoc("ThermostatStatus", "ThermostatMode", "mode", "1");
      // Dependencies (supplier, client)
      link(bme.createDependency(C["StatusMessageObserver"], ctl, "registers this::handleIncomingStatus"), "DashboardController", "StatusMessageObserver");
      link(bme.createDependency(ctl, main, "creates"), "DashboardMain", "DashboardController");
      link(bme.createDependency(frame, main, "creates"), "DashboardMain", "DashboardFrame");
      link(bme.createDependency(mqttPub, main, "creates"), "DashboardMain", "MqttCommandPublisher");
      link(bme.createDependency(mqttSub, main, "creates"), "DashboardMain", "MqttStatusSubscriber");
      link(bme.createDependency(lp, ctl, "use"), "DashboardController", "LightPayloads");
      link(bme.createDependency(tpay, ctl, "use"), "DashboardController", "ThermostatPayloads");
      link(bme.createDependency(ctl, frame, "binds"), "DashboardFrame", "DashboardController");
  TM.endTransaction();

  TM.beginTransaction();
  var cde = pa.getDiagramEditorFactory().getClassDiagramEditor();
  cde.createClassDiagram(p, "Swing Dashboard Class Diagram");
  var cols = [
        ["DashboardMain", "MqttCommandPublisher", "MqttStatusSubscriber"],
        ["DashboardTopics", "CommandPublisher", "StatusSubscriber", "StatusMessageObserver"],
        ["DashboardController", "LightPayloads", "ThermostatPayloads"],
        ["DashboardView", "DashboardFrame", "ThermostatStatus", "ThermostatMode"],
        ["ThermostatPanel.CommandHandler", "ThermostatPanel", "RoomLightPanel", "LightSwitch", "LightState"],
      ];
  var np = {};
  var x = 40;
  cols.forEach(function (col) {
    var y = 40, maxW = 0;
    col.forEach(function (n) {
      var node = cde.createNodePresentation(C[n], new Point2D.Double(x, y));
      np[n] = node; y += node.getHeight() + 70; maxW = Math.max(maxW, node.getWidth());
    });
    x += maxW + 140;
  });
  LINKS.forEach(function (l) { cde.createLinkPresentation(l[0], np[l[1]], np[l[2]]); });
  TM.endTransaction();
  pa.saveAs("/Users/tobin/Documents/codingcoursework/csc3100/CSC3100_FinalProject/docs/dashboard/class-diagram.asta");
  print("Saved to /Users/tobin/Documents/codingcoursework/csc3100/CSC3100_FinalProject/docs/dashboard/class-diagram.asta");
  print("Done: " + Object.keys(C).length + " types, " + LINKS.length + " links");
} catch (e) {
  if (TM.isInTransaction()) TM.abortTransaction();
  print("FAILED: " + e);
  throw e;
}
