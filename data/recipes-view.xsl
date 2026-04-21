<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:param name="selectedUserId"/>

    <xsl:variable name="selectedSkill" select="/appData/users/user[@id=$selectedUserId]/cookingSkillLevel"/>

    <xsl:template match="/">
        <div class="xsl-card">
            <h2>XSL Recipe View</h2>
            <p class="hint">Yellow rows match selected user's skill. Green rows do not.</p>
            <table class="xsl-table">
                <thead>
                    <tr>
                        <th>Title</th>
                        <th>Cuisine 1</th>
                        <th>Cuisine 2</th>
                        <th>Difficulty</th>
                    </tr>
                </thead>
                <tbody>
                    <xsl:for-each select="/appData/recipes/recipe">
                        <tr>
                            <xsl:attribute name="class">
                                <xsl:choose>
                                    <xsl:when test="difficulty = $selectedSkill">match-skill</xsl:when>
                                    <xsl:otherwise>other-skill</xsl:otherwise>
                                </xsl:choose>
                            </xsl:attribute>
                            <td><xsl:value-of select="title"/></td>
                            <td><xsl:value-of select="cuisineTypes/cuisine[1]"/></td>
                            <td><xsl:value-of select="cuisineTypes/cuisine[2]"/></td>
                            <td><xsl:value-of select="difficulty"/></td>
                        </tr>
                    </xsl:for-each>
                </tbody>
            </table>
        </div>
    </xsl:template>
</xsl:stylesheet>
