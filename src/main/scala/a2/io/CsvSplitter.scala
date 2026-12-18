package a2.io

import scala.annotation.tailrec
import scala.io.Source

// ai-assisted: #1 (B)

/** Splits CSV text (RFC 4180) into records and fields.
 *
 * Quoted fields may contain commas, doubled quotes (`""`) and line breaks.
 * This object only splits text: it does no IO and never fails. Checking
 * column counts, blank records and values is the loader's job.
 */
object CsvSplitter:

  private val Quote = '"'
  private val Comma = ','
  private val ByteOrderMark = '﻿'

  /** Splits whole-file text into raw record strings.
   *
   * A line break ends a record only outside quotes. `\n`, `\r\n` and `\r`
   * are all accepted. Each record keeps its original text (quotes included),
   * so two records can be compared for exact duplicates. A blank line comes
   * back as an empty string; a final line break does not add an empty record.
   * A leading byte-order mark is dropped.
   *
   * @param text the full contents of a CSV file
   * @return the raw text of each record, in file order
   */
  def splitRecords(text: String): Vector[String] =
    val body = if text.headOption.contains(ByteOrderMark) then text.drop(1) else text

    @tailrec
    def loop(index: Int, start: Int, inQuotes: Boolean, acc: Vector[String]): Vector[String] =
      if index >= body.length then
        if start < body.length then acc :+ body.substring(start) else acc
      else
        val character = body.charAt(index)
        if character == Quote then loop(index + 1, start, !inQuotes, acc)
        else if !inQuotes && (character == '\n' || character == '\r') then
          val crlf = character == '\r' && index + 1 < body.length && body.charAt(index + 1) == '\n'
          val next = if crlf then index + 2 else index + 1
          loop(next, next, inQuotes = false, acc :+ body.substring(start, index))
        else
          loop(index + 1, start, inQuotes, acc)
          

    loop(0, 0, inQuotes = false, Vector.empty)

  /** Read the csv file line by line instead of loading in the entire file */
  def recordIterator(source: Source): Iterator[String] =
    source.getLines()

  /** Splits one raw record into its field values.
   *
   * Surrounding quotes are removed and `""` inside quotes becomes `"`.
   * Values are not trimmed. An empty record gives one empty field.
   *
   * @param record one record as returned by [[splitRecords]]
   * @return the field values, in column order
   */
  def splitFields(record: String): Vector[String] =
    @tailrec
    def loop(index: Int, inQuotes: Boolean, field: String, acc: Vector[String]): Vector[String] =
      if index >= record.length then
        acc :+ field
      else
        val character = record.charAt(index)
        val doubledQuote = index + 1 < record.length && record.charAt(index + 1) == Quote
        if inQuotes && character == Quote && doubledQuote then
          loop(index + 2, true, field + Quote, acc)
          else if character == Quote then
            loop(index + 1, !inQuotes, field, acc)
          else if !inQuotes && character == Comma then
            loop(index + 1, false, "", acc :+ field)
          else
            loop(index + 1, inQuotes, field + character, acc)

    loop(0, inQuotes = false, "", Vector.empty)

  /** Splits whole-file text straight into fields, record by record.
   *
   * @param text the full contents of a CSV file
   * @return the fields of each record, in file order
   */
  def split(text: String): Vector[Vector[String]] =
    splitRecords(text).map(splitFields)
