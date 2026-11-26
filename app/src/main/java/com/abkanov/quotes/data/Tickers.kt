package com.abkanov.quotes.data

/** Fixed list of securities from the assignment. */
val DEFAULT_TICKERS: List<String> = listOf(
    "SP500.IDX", "AAPL.US", "RSTI", "GAZP", "MRKZ", "RUAL", "HYDR", "MRKS", "SBER", "FEES",
    "TGKA", "VTBR", "ANH.US", "VICL.US", "BURG.US", "NBL.US", "YETI.US", "WSFS.US", "NIO.US",
    "DXC.US", "MIC.US", "HSBC.US", "EXPN.EU", "GSK.EU", "SHP.EU", "MAN.EU", "DB1.EU", "MUV2.EU",
    "TATE.EU", "KGF.EU", "MGGT.EU", "SGGD.EU",
)

fun logoUrl(ticker: String): String =
    "https://tradernet.com/logos/get-logo-by-ticker?ticker=${ticker.lowercase()}"
