const fs = require('fs')
const fsExtra = require('fs-extra')
// const minify = require('html-minifier').minify
const appName = 'com.awspaas.user.apps.systemnews'
const moveFile = () => {
    const indexSourcePath = 'dist'
    const indexSourceFile = indexSourcePath + '/index.html'
    const indexTargetPath = 'dist/template/page'
    const indexTargetFile = indexTargetPath + '/index.html'
    fs.mkdir(indexTargetPath, { recursive: true }, (err) => {
        if (err) throw err
        fs.rename(indexSourceFile, indexTargetFile, (err) => {
            if (err) throw err
            console.log('成功移动' + indexSourceFile)
            const assetsSourcePath = 'dist'
            const assetsSourceFile = assetsSourcePath + '/assets'
            const assetsTargetPath = 'dist/web/' + appName
            const assetsTargetFile = assetsTargetPath + '/assets'
            fs.mkdir(assetsTargetPath, { recursive: true }, (err) => {
                if (err) throw err
                fsExtra.move(assetsSourceFile, assetsTargetFile, { overwrite: true }, (err) => {
                    if (err) throw err
                    console.log('成功移动' + assetsSourceFile)
                })
            })
        })
    })
}
fs.readFile('dist/index.html', 'utf8', function(err, data) {
    if (err) {
        console.error(err)
        return
    }

    let modifiedData = data.replace(/\.\/assets/g, '../apps/' + appName + '/assets')

    let replaceContent = fs.readFileSync('tools/replace.js', 'utf8')

    const regex = /(<script\s+type="text\/javascript"\s+id="willReplace">)([^]*?)(<\/script>)/

    modifiedData = modifiedData.replace(regex, (match, startTag, scriptContent, endTag) => {
        return startTag + '\n' + replaceContent + endTag
    })
    // modifiedData = minify(modifiedData, {
    //     collapseWhitespace: true,
    //     minifyCSS: true,
    //     minifyJS: true,
    //     removeComments: true
    // })
    fs.writeFile('dist/index.html', modifiedData, 'utf8', (err) => {
        if (err) {
            console.error(err)
            return
        }
        console.log('成功修改dist/index.html')
        // moveFile()
    })
})
