package org.example.natspring.devicestate.mongodb

data class PropertyValue(
    val numericValue: Double?,
    val stringValue: String?,
    val booleanValue: Boolean?,
    val dataValue: ByteArray?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PropertyValue) return false
        return numericValue == other.numericValue &&
            stringValue == other.stringValue &&
            booleanValue == other.booleanValue &&
            dataValue.contentEquals(other.dataValue)
    }

    override fun hashCode(): Int {
        var result = numericValue?.hashCode() ?: 0
        result = 31 * result + (stringValue?.hashCode() ?: 0)
        result = 31 * result + (booleanValue?.hashCode() ?: 0)
        result = 31 * result + (dataValue?.contentHashCode() ?: 0)
        return result
    }
}

private fun ByteArray?.contentEquals(other: ByteArray?): Boolean =
    if (this == null) other == null else other != null && this.contentEquals(other)
