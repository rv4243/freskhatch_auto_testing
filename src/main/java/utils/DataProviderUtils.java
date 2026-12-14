package utils;

import config.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel data management utility supporting:
 * <ul>
 *     <li>Cloning {@code src/main/resources/FreshKatchTestData.xlsx} into {@code Test-Results/}</li>
 *     <li>TestNG {@code @DataProvider(name = "dataForTest")} driven by the {@code TestCase} master sheet</li>
 *     <li>Keyed child sheet lookups by {@code TestCaseID}</li>
 *     <li>Thread-safe synchronized result &amp; cell writebacks into the cloned workbook</li>
 * </ul>
 */
public final class DataProviderUtils {

    private static final Logger LOG = LogManager.getLogger(DataProviderUtils.class);
    private static final Object EXCEL_LOCK = new Object();

    private DataProviderUtils() {
    }

    /**
     * Clones the master Excel workbook from {@code src/main/resources/FreshKatchTestData.xlsx}
     * to {@code Test-Results/FreshKatchTestData.xlsx}.
     */
    public static synchronized void cloneWorkbookToResults() {
        Path source = FrameworkConstants.MASTER_EXCEL_PATH;
        Path target = FrameworkConstants.CLONED_EXCEL_PATH;
        if (!Files.exists(source)) {
            throw new IllegalStateException("Master test data workbook not found: " + source);
        }
        try {
            Files.createDirectories(target.getParent());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            LOG.info("Cloned workbook {} -> {}", source, target);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to clone workbook to Test-Results: " + target, e);
        }
    }

    public static synchronized void ensureClonedWorkbook() {
        if (!Files.exists(FrameworkConstants.CLONED_EXCEL_PATH)) {
            cloneWorkbookToResults();
        }
    }

    /**
     * Universal TestNG {@code @DataProvider} returning {@code Object[][]} of {@code Map<String, String>}
     * merged from the {@code TestCase} master sheet and the module's keyed child sheet.
     */
    @DataProvider(name = "dataForTest")
    public static Object[][] dataForTest(Method method, ITestContext context) {
        ensureClonedWorkbook();
        String targetSheet = resolveTargetSheetName(method, context);
        List<Map<String, String>> masterRows = readSheetAsMaps(FrameworkConstants.MASTER_SHEET_NAME);

        List<Map<String, String>> runnableRows = new ArrayList<>();
        for (Map<String, String> masterRow : masterRows) {
            String runMode = masterRow.getOrDefault(FrameworkConstants.COL_RUN_MODE, "");
            if (!isRunModeEnabled(runMode)) {
                continue;
            }
            String rowSheet = masterRow.getOrDefault(FrameworkConstants.COL_SHEET_NAME, "");
            String rowModule = masterRow.getOrDefault(FrameworkConstants.COL_MODULE, "");
            if (!targetSheet.equalsIgnoreCase(rowSheet) && !targetSheet.equalsIgnoreCase(rowModule)) {
                continue;
            }

            String testMethod = masterRow.getOrDefault(FrameworkConstants.COL_TEST_METHOD, "").trim();
            if (!testMethod.isEmpty() && method != null && !testMethod.equalsIgnoreCase(method.getName())) {
                continue;
            }

            String testCaseId = masterRow.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "").trim();
            String childSheetName = !rowSheet.isBlank() ? rowSheet.trim() : targetSheet;
            List<Map<String, String>> childRows = getChildRows(childSheetName, testCaseId);

            if (childRows.isEmpty()) {
                Map<String, String> merged = new LinkedHashMap<>(masterRow);
                merged.putIfAbsent(FrameworkConstants.COL_SHEET_NAME, childSheetName);
                runnableRows.add(merged);
            } else {
                for (Map<String, String> childRow : childRows) {
                    String childRunMode = childRow.getOrDefault(FrameworkConstants.COL_RUN_MODE, "");
                    if (!childRunMode.isEmpty() && !isRunModeEnabled(childRunMode)) {
                        continue;
                    }
                    Map<String, String> merged = new LinkedHashMap<>(masterRow);
                    merged.putAll(childRow);
                    merged.put(FrameworkConstants.COL_SHEET_NAME, childSheetName);
                    merged.putIfAbsent(FrameworkConstants.COL_TEST_CASE_ID, testCaseId);
                    runnableRows.add(merged);
                }
            }
        }

        LOG.info("DataProvider '{}' resolved {} runnable row(s) for sheet '{}' / method '{}'",
                "dataForTest", runnableRows.size(), targetSheet, method != null ? method.getName() : "");

        Object[][] result = new Object[runnableRows.size()][1];
        for (int i = 0; i < runnableRows.size(); i++) {
            result[i][0] = runnableRows.get(i);
        }
        return result;
    }

    /**
     * Returns the first matching row from {@code sheetName} keyed by {@code TestCaseID}.
     */
    public static Map<String, String> getChildRow(String sheetName, String testCaseId) {
        List<Map<String, String>> rows = getChildRows(sheetName, testCaseId);
        return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
    }

    /**
     * Returns all matching rows from {@code sheetName} keyed by {@code TestCaseID}.
     */
    public static List<Map<String, String>> getChildRows(String sheetName, String testCaseId) {
        if (sheetName == null || sheetName.isBlank() || testCaseId == null || testCaseId.isBlank()) {
            return Collections.emptyList();
        }
        List<Map<String, String>> sheetRows = readSheetAsMaps(sheetName);
        List<Map<String, String>> matched = new ArrayList<>();
        for (Map<String, String> row : sheetRows) {
            String rowId = row.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "").trim();
            if (testCaseId.trim().equalsIgnoreCase(rowId)) {
                matched.add(row);
            }
        }
        return matched;
    }

    public static List<Map<String, String>> readSheetAsMaps(String sheetName) {
        ensureClonedWorkbook();
        return readSheetAsMaps(FrameworkConstants.getClonedExcelPath(), sheetName);
    }

    public static List<Map<String, String>> readSheetAsMaps(String workbookPath, String sheetName) {
        synchronized (EXCEL_LOCK) {
            List<Map<String, String>> rows = new ArrayList<>();
            try (FileInputStream fis = new FileInputStream(workbookPath);
                 Workbook workbook = WorkbookFactory.create(fis)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    LOG.warn("Sheet '{}' not found in workbook {}", sheetName, workbookPath);
                    return rows;
                }
                Row headerRow = sheet.getRow(0);
                if (headerRow == null) {
                    return rows;
                }
                DataFormatter formatter = new DataFormatter();
                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

                int colCount = headerRow.getLastCellNum();
                List<String> headers = new ArrayList<>(colCount);
                for (int c = 0; c < colCount; c++) {
                    headers.add(getCellValueAsString(headerRow.getCell(c), formatter, evaluator).trim());
                }

                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null || isRowEmpty(row, colCount, formatter, evaluator)) {
                        continue;
                    }
                    Map<String, String> rowMap = new LinkedHashMap<>();
                    for (int c = 0; c < colCount; c++) {
                        String header = headers.get(c);
                        if (header.isEmpty()) {
                            continue;
                        }
                        String val = getCellValueAsString(row.getCell(c), formatter, evaluator).trim();
                        rowMap.put(header, val);
                    }
                    rows.add(rowMap);
                }
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Error reading sheet '" + sheetName + "' from " + workbookPath, e);
            }
            return rows;
        }
    }

    /**
     * Thread-safe synchronized writeback of {@code Status}, {@code ExecutionTime}, and {@code Remarks}
     * to the cloned workbook in {@code Test-Results/FreshKatchTestData.xlsx} for both the
     * {@code TestCase} master sheet and the module child sheet.
     */
    public static synchronized void writeTestResult(
            String sheetName,
            String testCaseId,
            String status,
            String executionTime,
            String remarks) {
        if (testCaseId == null || testCaseId.isBlank()) {
            return;
        }
        ensureClonedWorkbook();
        synchronized (EXCEL_LOCK) {
            String workbookPath = FrameworkConstants.getClonedExcelPath();
            try (FileInputStream fis = new FileInputStream(workbookPath);
                 Workbook workbook = WorkbookFactory.create(fis)) {
                updateRowColumns(workbook, FrameworkConstants.MASTER_SHEET_NAME, testCaseId,
                        status, executionTime, remarks);
                if (sheetName != null && !sheetName.isBlank()
                        && !FrameworkConstants.MASTER_SHEET_NAME.equalsIgnoreCase(sheetName)) {
                    updateRowColumns(workbook, sheetName, testCaseId, status, executionTime, remarks);
                }
                try (FileOutputStream fos = new FileOutputStream(workbookPath)) {
                    workbook.write(fos);
                }
            } catch (Exception e) {
                LOG.warn("Failed to write test result for {}: {}", testCaseId, e.getMessage());
            }
        }
    }

    /**
     * Thread-safe synchronized writeback of an arbitrary column value in the cloned workbook
     * for the row matching {@code testCaseId}.
     */
    public static synchronized void writeCellValue(
            String sheetName,
            String testCaseId,
            String columnName,
            String value) {
        if (sheetName == null || sheetName.isBlank()
                || testCaseId == null || testCaseId.isBlank()
                || columnName == null || columnName.isBlank()) {
            return;
        }
        ensureClonedWorkbook();
        synchronized (EXCEL_LOCK) {
            String workbookPath = FrameworkConstants.getClonedExcelPath();
            try (FileInputStream fis = new FileInputStream(workbookPath);
                 Workbook workbook = WorkbookFactory.create(fis)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    return;
                }
                DataFormatter formatter = new DataFormatter();
                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
                int idCol = findOrCreateColumnIndex(sheet, FrameworkConstants.COL_TEST_CASE_ID, false, formatter, evaluator);
                int targetCol = findOrCreateColumnIndex(sheet, columnName, true, formatter, evaluator);
                if (idCol < 0 || targetCol < 0) {
                    return;
                }
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    String rowId = getCellValueAsString(row.getCell(idCol), formatter, evaluator).trim();
                    if (testCaseId.trim().equalsIgnoreCase(rowId)) {
                        Cell cell = row.getCell(targetCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        cell.setCellValue(value != null ? value : "");
                    }
                }
                try (FileOutputStream fos = new FileOutputStream(workbookPath)) {
                    workbook.write(fos);
                }
            } catch (Exception e) {
                LOG.warn("Failed to write cell {}={} for {}: {}", columnName, value, testCaseId, e.getMessage());
            }
        }
    }

    private static void updateRowColumns(
            Workbook workbook,
            String sheetName,
            String testCaseId,
            String status,
            String executionTime,
            String remarks) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            return;
        }
        DataFormatter formatter = new DataFormatter();
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        int idCol = findOrCreateColumnIndex(sheet, FrameworkConstants.COL_TEST_CASE_ID, false, formatter, evaluator);
        if (idCol < 0) {
            return;
        }
        int statusCol = findOrCreateColumnIndex(sheet, FrameworkConstants.COL_STATUS, true, formatter, evaluator);
        int timeCol = findOrCreateColumnIndex(sheet, FrameworkConstants.COL_EXECUTION_TIME, true, formatter, evaluator);
        int remarksCol = findOrCreateColumnIndex(sheet, FrameworkConstants.COL_REMARKS, true, formatter, evaluator);

        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            String rowId = getCellValueAsString(row.getCell(idCol), formatter, evaluator).trim();
            if (testCaseId.trim().equalsIgnoreCase(rowId)) {
                row.getCell(statusCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                        .setCellValue(status != null ? status : "");
                row.getCell(timeCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                        .setCellValue(executionTime != null ? executionTime : "");
                row.getCell(remarksCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                        .setCellValue(remarks != null ? remarks : "");
            }
        }
    }

    private static int findOrCreateColumnIndex(
            Sheet sheet,
            String columnName,
            boolean createIfMissing,
            DataFormatter formatter,
            FormulaEvaluator evaluator) {
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            if (!createIfMissing) {
                return -1;
            }
            headerRow = sheet.createRow(0);
        }
        int lastCell = Math.max(0, headerRow.getLastCellNum());
        for (int c = 0; c < lastCell; c++) {
            String header = getCellValueAsString(headerRow.getCell(c), formatter, evaluator).trim();
            if (columnName.equalsIgnoreCase(header)) {
                return c;
            }
        }
        if (!createIfMissing) {
            return -1;
        }
        Cell newHeader = headerRow.createCell(lastCell);
        newHeader.setCellValue(columnName);
        return lastCell;
    }

    private static String resolveTargetSheetName(Method method, ITestContext context) {
        if (context != null && context.getCurrentXmlTest() != null) {
            String param = context.getCurrentXmlTest().getParameter("sheetName");
            if (param != null && !param.isBlank()) {
                return param.trim();
            }
        }
        if (method != null) {
            String className = method.getDeclaringClass().getSimpleName();
            return switch (className) {
                case "OrdersTest" -> "Orders";
                case "CustomersTest" -> "Customers";
                case "BeatPlanningTest" -> "BeatPlanning";
                case "PostalTest" -> "Postal";
                case "FreshkatchApiTest" -> "FreshkatchApi";
                case "DeliveryTrackTest" -> "DeliveryTrack";
                default -> className.endsWith("Test")
                        ? className.substring(0, className.length() - 4)
                        : className;
            };
        }
        return FrameworkConstants.MASTER_SHEET_NAME;
    }

    private static boolean isRunModeEnabled(String runMode) {
        String val = runMode != null ? runMode.trim() : "";
        return "Y".equalsIgnoreCase(val) || "YES".equalsIgnoreCase(val) || "TRUE".equalsIgnoreCase(val);
    }

    private static boolean isRowEmpty(Row row, int colCount, DataFormatter formatter, FormulaEvaluator evaluator) {
        for (int c = 0; c < colCount; c++) {
            if (!getCellValueAsString(row.getCell(c), formatter, evaluator).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private static String getCellValueAsString(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell, evaluator);
    }
}
