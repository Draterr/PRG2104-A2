package a2.io

// ai-assisted: #N (B)  <- replace N with your Template 2 entry number
// Check each expected value by hand before you keep it.

class CsvSplitterSuite extends munit.FunSuite:

  test("plain records split on line breaks and commas"):
    val text = "State,Crop\nKerala,Rice\n"
    // 2 lines; the trailing newline adds no record
    assertEquals(CsvSplitter.splitRecords(text), Vector("State,Crop", "Kerala,Rice"))
    assertEquals(CsvSplitter.splitFields("Kerala,Rice"), Vector("Kerala", "Rice"))

  test("comma inside quotes stays in the field"):
    // "Rice, paddy" is one field, quotes removed
    assertEquals(CsvSplitter.splitFields("Kerala,\"Rice, paddy\",12"), Vector("Kerala", "Rice, paddy", "12"))

  test("doubled quote becomes one quote"):
    // "a ""b"" c" -> a "b" c
    assertEquals(CsvSplitter.splitFields("\"a \"\"b\"\" c\",x"), Vector("a \"b\" c", "x"))

  test("line break inside quotes does not end the record"):
    val text = "id,note\n1,\"two\nlines\"\n2,ok"
    // header + record 1 (spans 2 physical lines) + record 2 = 3 records
    val records = CsvSplitter.splitRecords(text)
    assertEquals(records.size, 3)
    assertEquals(CsvSplitter.splitFields(records(1)), Vector("1", "two\nlines"))

  test("CRLF endings, blank lines and empty fields"):
    val text = "a,b\r\n\r\n1,\r\n"
    // header, blank line (""), record "1," -> fields "1" and ""
    assertEquals(CsvSplitter.splitRecords(text), Vector("a,b", "", "1,"))
    assertEquals(CsvSplitter.splitFields("1,"), Vector("1", ""))

  test("raw record text is kept for duplicate checks"):
    val text = "x\n\"A, B\",1\n\"A, B\",1"
    val records = CsvSplitter.splitRecords(text)
    // records 1 and 2 have identical text, quotes included
    assertEquals(records(1), "\"A, B\",1")
    assertEquals(records(1), records(2))