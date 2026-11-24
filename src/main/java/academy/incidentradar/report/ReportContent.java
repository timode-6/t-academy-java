package academy.incidentradar.report;

import java.util.List;

record ReportContent(String title, List<Section> sections) {

    ReportContent {
        sections = List.copyOf(sections);
    }

    record Section(String title, int level, List<Table> tables) {
        Section {
            if (level < 1) {
                throw new IllegalArgumentException("Уровень секции должен быть положительным");
            }
            tables = List.copyOf(tables);
        }
    }

    record Table(List<String> headers, List<List<String>> rows) {
        Table {
            headers = List.copyOf(headers);

            if (headers.isEmpty()) {
                throw new IllegalArgumentException("Таблица должна содержать хотя бы один заголовок");
            }

            int columnCount = headers.size();

            rows = rows.stream().map(List::copyOf).toList();

            if (rows.stream().anyMatch(row -> row.size() != columnCount)) {
                throw new IllegalArgumentException(
                        "Количество ячеек в строке должно совпадать с количеством заголовков");
            }
        }
    }
}
