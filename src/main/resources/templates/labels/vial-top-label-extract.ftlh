<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8" />
  <title>Culture label</title>
  <style>
    /*
     * Brady THT-163-499-3 (B-499 nylon cloth) on a Brady IP600:
     * 1.675in (42.55mm) liner, one 1in x 0.375in rectangle + one 0.375in circle per row.
     * One PDF page = one die-cut label; the printer's gap sensor handles the 0.5in repeat.
     */
    @page {
      size: 42.55mm 9.53mm;
      margin: 0;
    }

    body {
      margin: 0;
      font-family: Arial, sans-serif;
      color: #111;
    }

    .label {
      position: relative;
      width: 42.55mm;
      height: 9.53mm;
      overflow: hidden;
      page-break-inside: avoid;
    }

    .label-break {
      page-break-after: always;
    }

    /* Horizontal offsets of the rectangle and circle on the liner; adjust after a test print if needed. */
    .details {
      position: absolute;
      left: 3mm;
      top: 0;
      box-sizing: border-box;
      width: 25.4mm;
      height: 9.53mm;
    }

    .type {
      position: absolute;
      top: 0.25mm;
      left: 0.6mm;
      width: 2.5mm;
      font-size: 4px;
      font-weight: bold;
      line-height: 1.2mm;
      text-align: center;
    }

    .scientific-name,
    .sample-name {
      position: absolute;
      left: 4mm;
      margin: 0;
      white-space: nowrap;
    }

    /* Keep long names inside the rectangle (.details); clip instead of running into the circle. */
    .scientific-name {
      top: 0.7mm;
      right: 0.5mm;
      overflow: hidden;
      font-size: 7px;
    }

    .sample-name {
      top: 3.2mm;
      right: 0.5mm;
      overflow: hidden;
      font-size: 11px;
      font-weight: bold;
    }

    .preparation-date,
    .tube-id {
      position: absolute;
      top: 6.5mm;
      font-size: 7px;
      margin: 0;
      white-space: nowrap;
    }

    .preparation-date {
      left: 4mm;
    }

    .tube-id {
      left: 14mm;
      right: 0.5mm;
      overflow: hidden;
    }

    .sample-code {
      position: absolute;
      left: 30.6mm;
      top: 0;
      box-sizing: border-box;
      width: 9.53mm;
      height: 9.53mm;
      border-radius: 50%;
      overflow: hidden;
    }

    .sample-code-content {
      display: table;
      width: 100%;
      height: 100%;
      text-align: center;
    }

    .sample-code-cell {
      display: table-cell;
      vertical-align: middle;
      font-size: 6px;
      line-height: 1.1;
      white-space: nowrap;
    }
  </style>
</head>
<body>
<#--
  Largest font size (px, 6 down to 2) whose text block fits inside the 9.53mm circle.
  Glyph width is estimated at 0.68em; the block's corners must stay within a 4.4mm radius.
-->
<#function fitCodeFontPx parts fallback>
  <#local lineCount = 1>
  <#local maxLength = fallback?length>
  <#if parts?size gt 0>
    <#local lineCount = parts?size>
    <#local maxLength = 0>
    <#list parts as part>
      <#if part?length gt maxLength><#local maxLength = part?length></#if>
    </#list>
  </#if>
  <#list 0..15 as step>
    <#local px = 6 - step * 0.25>
    <#local mm = px * 0.2646>
    <#local halfWidth = maxLength * 0.68 * mm / 2>
    <#local halfHeight = lineCount * 1.1 * mm / 2>
    <#if halfWidth * halfWidth + halfHeight * halfHeight lte 4.4 * 4.4>
      <#return px>
    </#if>
  </#list>
  <#return 2>
</#function>
<#list elements as element>
  <#assign attributes = element.data.attributes>
  <#assign materialSampleName = (attributes.materialSampleName)!''>
  <#assign tubeId = ''>
  <#list (attributes.identifiers)![] as identifier>
    <#if identifier?is_hash && (identifier.type!'') == "tube_id">
      <#assign tubeId = identifier.value!''>
      <#break>
    </#if>
  </#list>
  <#assign codeParts = materialSampleName?matches(r"\p{L}+|\p{N}+")>
  <#assign codeFontPx = fitCodeFontPx(codeParts, materialSampleName)>
  <section class="label<#if element?has_next> label-break</#if>">
    <div class="details">
      <#if (attributes.materialSampleType!'') == "MOLECULAR_SAMPLE">
        <div class="type">E<br />X<br />T<br />R<br />A<br />C<br />T</div>
      </#if>
      <p class="scientific-name">${(attributes.effectiveScientificName)!''}</p>
      <p class="sample-name">${materialSampleName}</p>
      <p class="preparation-date">${(attributes.preparationManagedAttributes.inoculation_date_date)!''}</p>
      <p class="tube-id">${tubeId}</p>
    </div>
    <div class="sample-code">
      <div class="sample-code-content">
        <div class="sample-code-cell" style="font-size: ${codeFontPx?c}px;">
          <#list codeParts as codePart>
            <div>${codePart}</div>
          <#else>
            <div>${materialSampleName}</div>
          </#list>
        </div>
      </div>
    </div>
  </section>
</#list>
</body>
</html>
