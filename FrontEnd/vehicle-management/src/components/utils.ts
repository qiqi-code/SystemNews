export const getStrByFileSize = (size: string): string => {
	if (!size || size.length === 0) return ''
	let realSize = 0
	try {
		realSize = parseInt(size)
	} catch (e) {
		return ''
	}
	if (realSize < 1024) {
		return size + 'B'
	} else if (realSize < 1024 * 1024) {
		return (realSize / 1024).toFixed(2) + 'KB'
	} else if (realSize < 1024 * 1024 * 1024) {
		return (realSize / (1024 * 1024)).toFixed(2) + 'MB'
	} else {
		return (realSize / (1024 * 1024 * 1024)).toFixed(2) + 'GB'
	}
}
