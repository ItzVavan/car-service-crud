<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>
    <xsl:template match="/">
        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title><xsl:value-of select="projectDocumentation/metadata/title"/></title>
                <style>
                    body { font-family: Segoe UI, Arial, sans-serif; max-width: 1100px; margin: 32px auto; padding: 0 20px; color: #1e293b; background: #f8fafc; }
                    h1, h2, h3 { color: #0f172a; }
                    .card { background: #fff; border: 1px solid #dce3ee; border-radius: 8px; padding: 18px; margin-bottom: 18px; }
                    table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 14px; }
                    th, td { border: 1px solid #cbd5e1; padding: 8px 10px; text-align: left; vertical-align: top; }
                    th { background: #e2e8f0; }
                    code { background: #f1f5f9; padding: 2px 5px; border-radius: 4px; font-family: Consolas, monospace; }
                </style>
            </head>
            <body>
                <h1><xsl:value-of select="projectDocumentation/metadata/title"/></h1>
                <div class="card">
                    <p><strong>Описание:</strong> <xsl:value-of select="projectDocumentation/metadata/summary"/></p>
                    <p><strong>Стек:</strong> <xsl:value-of select="projectDocumentation/metadata/stack"/></p>
                    <p><strong>Схема БД:</strong> <code><xsl:value-of select="projectDocumentation/database/@schema"/></code> (<xsl:value-of select="projectDocumentation/database/@engine"/>)</p>
                </div>

                <h2>1. Схема базы данных</h2>
                <div class="card">
                    <table>
                        <thead>
                            <tr><th>Таблица</th><th>Описание</th><th>Ключи и столбцы</th></tr>
                        </thead>
                        <tbody>
                            <xsl:for-each select="projectDocumentation/database/tables/table">
                                <tr>
                                    <td><code><xsl:value-of select="@name"/></code></td>
                                    <td><xsl:value-of select="summary"/></td>
                                    <td>
                                        <xsl:for-each select="columns/column">
                                            <div><code><xsl:value-of select="@name"/></code> (<xsl:value-of select="@type"/>) — <xsl:value-of select="."/></div>
                                        </xsl:for-each>
                                    </td>
                                </tr>
                            </xsl:for-each>
                        </tbody>
                    </table>
                </div>

                <h2>2. Модули и классы Java</h2>
                <xsl:for-each select="projectDocumentation/modules/module">
                    <div class="card">
                        <h3>Модуль: <xsl:value-of select="@name"/> (таблица <code><xsl:value-of select="@table"/></code>)</h3>
                        <p><xsl:value-of select="summary"/></p>
                        <p><strong>MVC URL:</strong> <code><xsl:value-of select="routes/@mvc"/></code> | <strong>REST URL:</strong> <code><xsl:value-of select="routes/@rest"/></code></p>
                        <table>
                            <thead>
                                <tr><th>Класс</th><th>Роль</th><th>Назначение и ключевые методы</th></tr>
                            </thead>
                            <tbody>
                                <xsl:for-each select="classes/class">
                                    <tr>
                                        <td><code><xsl:value-of select="@name"/></code></td>
                                        <td><xsl:value-of select="@role"/></td>
                                        <td>
                                            <div><xsl:value-of select="summary"/></div>
                                            <xsl:if test="methods/method">
                                                <ul>
                                                    <xsl:for-each select="methods/method">
                                                        <li><code><xsl:value-of select="@signature"/></code> — <xsl:value-of select="."/></li>
                                                    </xsl:for-each>
                                                </ul>
                                            </xsl:if>
                                        </td>
                                    </tr>
                                </xsl:for-each>
                            </tbody>
                        </table>
                    </div>
                </xsl:for-each>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
