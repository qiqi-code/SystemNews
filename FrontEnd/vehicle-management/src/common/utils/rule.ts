export const isUndefinedOrNull = (str: any | undefined | null) => {
	return (str ?? true) === true
}

export const isEmpty = (str: string | undefined | null) => {
	return isUndefinedOrNull(str) || str === '' || str?.trim() === ''
}

export type FieldRule = {
	required?: boolean
	max?: number
	min?: number
	// 正则
	pattern?: RegExp
}

export const checkInputRule = (
	str: string | undefined | null,
	rule: FieldRule | undefined,
	label: string,
	type: 'text' | 'number' | 'password' | undefined
) => {
	const isRuleUndefinedOrNull = isUndefinedOrNull(rule)
	if (isRuleUndefinedOrNull) return ''
	const isStrEmpty = isEmpty(str)
	if (isStrEmpty && rule!.required) {
		return `${label}必填`
	}
	if (isStrEmpty && !rule!.required) {
		return ''
	}
	if (type !== 'number') {
		if (!isUndefinedOrNull(rule!.max) && str!.length > (rule!.max ?? 999)) {
			return `${label}最多${rule!.max}个字符`
		}
		if (!isUndefinedOrNull(rule!.min) && str!.length < (rule!.min ?? 0)) {
			return `${label}最少${rule!.min}个字符`
		}
	} else {
		if (!isUndefinedOrNull(rule!.max) && parseInt(str!) > (rule!.max ?? 999999999)) {
			return `${label}最大${rule!.max}`
		}
		if (!isUndefinedOrNull(rule!.min) && parseInt(str!) < (rule!.min ?? -999999999)) {
			return `${label}最小${rule!.min}`
		}
	}

	if (rule!.pattern && !rule!.pattern.test(str!)) {
		return `${label}格式不正确`
	}
	if (rule!.pattern && rule!.pattern.test(str!)) {
		return ''
	}
	return ''
}
