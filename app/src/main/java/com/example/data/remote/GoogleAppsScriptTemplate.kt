package com.example.data.remote

object GoogleAppsScriptTemplate {
    val FULL_CODE = """
function getSheet_() {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = ss.getSheetByName("Nevta") || ss.getSheets()[0];
  if (sheet.getLastRow() === 0) {
    sheet.appendRow(["id", "naam", "pata", "rakam", "addedBy", "timestamp"]);
  }
  return sheet;
}

function jsonOut_(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function doGet(e) {
  try {
    var sheet = getSheet_();
    var lastRow = sheet.getLastRow();
    var entries = [];
    if (lastRow > 1) {
      var values = sheet.getRange(2, 1, lastRow - 1, 5).getValues();
      for (var i = 0; i < values.length; i++) {
        var row = values[i];
        var naam = String(row[1] || "").trim();
        var rakam = Number(row[3] || 0);
        if (naam !== "" || rakam > 0) {
          entries.push({
            id: String(row[0] || (i + 1)),
            naam: naam,
            pata: String(row[2] || "").trim(),
            rakam: rakam,
            addedBy: String(row[4] || "").trim()
          });
        }
      }
    }
    return jsonOut_({ status: "ok", entries: entries });
  } catch (err) {
    return jsonOut_({ status: "error", message: err.toString() });
  }
}

function doPost(e) {
  var lock = LockService.getScriptLock();
  lock.waitLock(10000);
  try {
    var data = JSON.parse(e.postData.contents);
    var action = data.action;
    var sheet = getSheet_();
    var lastRow = sheet.getLastRow();

    if (action === "add") {
      var naam = String(data.naam || "").trim();
      var pata = String(data.pata || "").trim();
      var rakam = Number(data.rakam || 0);
      var addedBy = String(data.addedBy || "").trim();
      var force = data.force === true;

      if (!force && lastRow > 1) {
        var rows = sheet.getRange(2, 1, lastRow - 1, 5).getValues();
        for (var i = 0; i < rows.length; i++) {
          var existingName = String(rows[i][1] || "").trim().toLowerCase();
          if (existingName === naam.toLowerCase()) {
            return jsonOut_({
              status: "duplicate",
              existing: {
                naam: String(rows[i][1] || ""),
                pata: String(rows[i][2] || ""),
                rakam: Number(rows[i][3] || 0)
              }
            });
          }
        }
      }

      var newId = String(new Date().getTime());
      sheet.appendRow([newId, naam, pata, rakam, addedBy, new Date()]);
      return jsonOut_({ status: "ok", id: newId });
    }

    if (action === "update") {
      var targetId = String(data.id || "");
      if (lastRow > 1) {
        var ids = sheet.getRange(2, 1, lastRow - 1, 1).getValues();
        for (var r = 0; r < ids.length; r++) {
          if (String(ids[r][0]) === targetId) {
            var rowNum = r + 2;
            sheet.getRange(rowNum, 2).setValue(String(data.naam || "").trim());
            sheet.getRange(rowNum, 3).setValue(String(data.pata || "").trim());
            sheet.getRange(rowNum, 4).setValue(Number(data.rakam || 0));
            return jsonOut_({ status: "ok" });
          }
        }
      }
      return jsonOut_({ status: "error", message: "Entry not found" });
    }

    if (action === "delete") {
      var delId = String(data.id || "");
      if (lastRow > 1) {
        var delIds = sheet.getRange(2, 1, lastRow - 1, 1).getValues();
        for (var d = 0; d < delIds.length; d++) {
          if (String(delIds[d][0]) === delId) {
            sheet.deleteRow(d + 2);
            return jsonOut_({ status: "ok" });
          }
        }
      }
      return jsonOut_({ status: "error", message: "Entry not found" });
    }

    return jsonOut_({ status: "error", message: "Unknown action" });
  } catch (err) {
    return jsonOut_({ status: "error", message: err.toString() });
  } finally {
    lock.releaseLock();
  }
}
""".trimIndent()
}
