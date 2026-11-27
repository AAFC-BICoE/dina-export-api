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
    .sample-name,
    .preparation-date {
      position: absolute;
      left: 4mm;
      margin: 0;
      white-space: nowrap;
    }

    .scientific-name {
      top: 0.7mm;
      font-size: 7px;
    }

    .sample-name {
      top: 3.2mm;
      font-size: 11px;
      font-weight: bold;
    }

    .preparation-date {
      top: 6.5mm;
      font-size: 7px;
    }

    .sample-code {
      position: absolute;
      left: 30.4mm;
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
    }
  </style>
</head>
<body>
<#list elements as element>
  <#assign attributes = element.data.attributes>
  <#assign materialSampleName = (attributes.materialSampleName)!''>
  <#assign codeMatches = materialSampleName?matches(r"^([A-Za-z]+)([0-9]+)([A-Za-z]*)$")>
  <section class="label<#if element?has_next> label-break</#if>">
    <div class="details">
      <#if (attributes.materialSampleType!'') == "CULTURE_STRAIN">
        <div class="type">C<br />U<br />L<br />T<br />U<br />R<br />E</div>
      </#if>
      <p class="scientific-name">${(attributes.effectiveScientificName)!''}</p>
      <p class="sample-name">${materialSampleName}</p>
      <p class="preparation-date">${(attributes.preparationDate)!''}</p>
    </div>
    <div class="sample-code">
      <div class="sample-code-content">
        <div class="sample-code-cell">
          <#if codeMatches?size gt 0>
            <#assign codeParts = codeMatches[0]?groups>
            <div>${codeParts[1]}</div>
            <div>${codeParts[2]}</div>
            <#if codeParts[3]?has_content>
              <div>${codeParts[3]}</div>
            </#if>
          <#else>
            <div>${materialSampleName}</div>
          </#if>
        </div>
      </div>
    </div>
  </section>
</#list>
</body>
</html>
